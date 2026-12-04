using SQLite;

namespace UserApp.Models;

// Name and date are kept so the favourite still shows if the event is removed from the cloud
public class FavouriteEvent
{
    [PrimaryKey]
    public string EventId { get; set; } = "";

    public string EventName { get; set; } = "";

    public string EventDate { get; set; } = "";

    public DateTime CreatedAt { get; set; }
}
