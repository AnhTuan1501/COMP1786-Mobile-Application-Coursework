using SQLite;

namespace UserApp.Models;

/// <summary>
/// One row of the local favourites table (SQLite on the phone).
/// The name and date are kept as well, so the favourites list can still show
/// something sensible if the event is later removed from the cloud.
/// </summary>
public class FavouriteEvent
{
    [PrimaryKey]
    public string EventId { get; set; } = "";

    public string EventName { get; set; } = "";

    public string EventDate { get; set; } = "";

    public DateTime CreatedAt { get; set; }
}
