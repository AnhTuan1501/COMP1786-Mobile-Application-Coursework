using System.Globalization;
using System.Text.Json.Serialization;

namespace UserApp.Models;

public class Event
{
    [JsonPropertyName("id")] public string Id { get; set; } = "";
    [JsonPropertyName("name")] public string Name { get; set; } = "";
    [JsonPropertyName("date")] public string Date { get; set; } = "";
    [JsonPropertyName("location")] public string Location { get; set; } = "";
    [JsonPropertyName("organiser")] public string Organiser { get; set; } = "";
    [JsonPropertyName("type")] public string Type { get; set; } = "";
    [JsonPropertyName("status")] public string Status { get; set; } = "";
    [JsonPropertyName("description")] public string Description { get; set; } = "";
    [JsonPropertyName("contactEmail")] public string ContactEmail { get; set; } = "";
    [JsonPropertyName("contactPhone")] public string ContactPhone { get; set; } = "";
    [JsonPropertyName("sessionCount")] public int SessionCount { get; set; }

    // Not stored in Firebase: set by the app from the local favourites database
    [JsonIgnore] public bool IsFavourite { get; set; }

    // False for a favourite whose event no longer exists in the cloud
    [JsonIgnore] public bool IsAvailable { get; set; } = true;

    [JsonIgnore] public string FavouriteIcon => IsFavourite ? "★" : "☆";

    [JsonIgnore] public string SessionCountText => SessionCount == 1 ? "1 session" : SessionCount + " sessions";

    [JsonIgnore]
    public DateTime DateValue
    {
        get
        {
            DateTime value;
            if (DateTime.TryParseExact(Date, "dd/MM/yyyy", CultureInfo.InvariantCulture, DateTimeStyles.None, out value))
            {
                return value;
            }
            return DateTime.MinValue;
        }
    }
}
