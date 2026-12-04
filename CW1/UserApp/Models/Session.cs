using System.Text.Json.Serialization;

namespace UserApp.Models;

/// <summary>
/// A session as uploaded by the admin app to Firebase (sessions/S-0001).
/// EventId links the session to its event (e.g. "E-0001").
/// </summary>
public class Session
{
    [JsonPropertyName("id")] public string Id { get; set; } = "";
    [JsonPropertyName("eventId")] public string EventId { get; set; } = "";
    [JsonPropertyName("name")] public string Name { get; set; } = "";
    [JsonPropertyName("time")] public string Time { get; set; } = "";
    [JsonPropertyName("speaker")] public string Speaker { get; set; } = "";
    [JsonPropertyName("room")] public string Room { get; set; } = "";
    [JsonPropertyName("type")] public string Type { get; set; } = "";
    [JsonPropertyName("description")] public string Description { get; set; } = "";

    [JsonIgnore]
    public string SpeakerAndRoom
    {
        get
        {
            string speaker = Speaker == "" ? "No speaker" : Speaker;
            string room = Room == "" ? "No room" : Room;
            return speaker + " · " + room;
        }
    }
}
