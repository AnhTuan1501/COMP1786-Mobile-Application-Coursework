using System.Text.Json;
using UserApp.Models;

namespace UserApp.Services;

/// <summary>
/// Reads the conference data that the admin app uploaded to the Firebase Realtime Database.
/// Uses the Firebase REST API (plain HTTP GET + JSON), so no extra Firebase library is needed.
/// The user app only reads; it never changes the admin's data.
/// </summary>
public static class FirebaseService
{
    private const string DatabaseUrl = "https://event-management-6d467-default-rtdb.asia-southeast1.firebasedatabase.app/";

    private static readonly HttpClient httpClient = new HttpClient { Timeout = TimeSpan.FromSeconds(15) };

    // Simple cache so every page does not download the same data again
    private static List<Event>? cachedEvents;
    private static List<Session>? cachedSessions;

    /// <summary>All events, sorted by date. forceRefresh = true always downloads fresh data.</summary>
    public static async Task<List<Event>> GetEventsAsync(bool forceRefresh = false)
    {
        if (cachedEvents == null || forceRefresh)
        {
            Dictionary<string, Event>? data = await GetAsync<Dictionary<string, Event>>("events.json");
            List<Event> events = new List<Event>();
            if (data != null)
            {
                foreach (KeyValuePair<string, Event> pair in data)
                {
                    pair.Value.Id = pair.Key;
                    events.Add(pair.Value);
                }
            }
            // Sort by date, then by name
            events.Sort((a, b) =>
            {
                int result = a.DateValue.CompareTo(b.DateValue);
                return result != 0 ? result : string.Compare(a.Name, b.Name, StringComparison.OrdinalIgnoreCase);
            });
            cachedEvents = events;
            cachedSessions = null; // sessions may have changed too
        }
        return cachedEvents;
    }

    /// <summary>The sessions of one event, sorted by time (HH:mm sorts correctly as text).</summary>
    public static async Task<List<Session>> GetSessionsForEventAsync(string eventId)
    {
        if (cachedSessions == null)
        {
            Dictionary<string, Session>? data = await GetAsync<Dictionary<string, Session>>("sessions.json");
            cachedSessions = new List<Session>();
            if (data != null)
            {
                foreach (KeyValuePair<string, Session> pair in data)
                {
                    pair.Value.Id = pair.Key;
                    cachedSessions.Add(pair.Value);
                }
            }
        }

        List<Session> result = new List<Session>();
        foreach (Session session in cachedSessions)
        {
            if (session.EventId == eventId)
            {
                result.Add(session);
            }
        }
        result.Sort((a, b) => string.Compare(a.Time, b.Time, StringComparison.Ordinal));
        return result;
    }

    /// <summary>One session by its id (e.g. S-0003), or null if it does not exist.</summary>
    public static async Task<Session?> GetSessionAsync(string sessionId)
    {
        Session? session = await GetAsync<Session>("sessions/" + Uri.EscapeDataString(sessionId) + ".json");
        if (session != null)
        {
            session.Id = sessionId;
        }
        return session;
    }

    /// <summary>One event by its id (e.g. E-0001), or null if it does not exist.</summary>
    public static async Task<Event?> GetEventAsync(string eventId)
    {
        Event? found = await GetAsync<Event>("events/" + Uri.EscapeDataString(eventId) + ".json");
        if (found != null)
        {
            found.Id = eventId;
        }
        return found;
    }

    // Downloads one path from Firebase and turns the JSON into a C# object.
    // Problems are turned into a FirebaseException with a message that can be shown to the user.
    private static async Task<T?> GetAsync<T>(string path)
    {
        if (Connectivity.Current.NetworkAccess != NetworkAccess.Internet)
        {
            throw new FirebaseException("No internet connection. Please check your Wi-Fi or mobile data and try again.");
        }

        try
        {
            HttpResponseMessage response = await httpClient.GetAsync(DatabaseUrl + path);
            if (!response.IsSuccessStatusCode)
            {
                throw new FirebaseException("The event server returned an error (" + (int)response.StatusCode + "). Please try again later.");
            }
            string json = await response.Content.ReadAsStringAsync();
            // Firebase returns "null" when nothing is stored at this path
            return JsonSerializer.Deserialize<T>(json);
        }
        catch (TaskCanceledException)
        {
            throw new FirebaseException("The event server took too long to answer. Please try again.");
        }
        catch (HttpRequestException)
        {
            throw new FirebaseException("Could not reach the event server. Please check your connection and try again.");
        }
        catch (JsonException)
        {
            throw new FirebaseException("The event data could not be read.");
        }
    }
}

/// <summary>An error whose message is friendly enough to show to the user.</summary>
public class FirebaseException : Exception
{
    public FirebaseException(string message) : base(message)
    {
    }
}
