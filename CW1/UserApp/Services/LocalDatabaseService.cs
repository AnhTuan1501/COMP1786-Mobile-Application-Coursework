using SQLite;
using UserApp.Models;

namespace UserApp.Services;

public static class LocalDatabaseService
{
    private static SQLiteAsyncConnection? connection;

    private static async Task<SQLiteAsyncConnection> GetConnectionAsync()
    {
        if (connection == null)
        {
            string path = Path.Combine(FileSystem.AppDataDirectory, "favourites.db3");
            connection = new SQLiteAsyncConnection(path);
            await connection.CreateTableAsync<FavouriteEvent>();
        }
        return connection;
    }

    public static async Task<List<FavouriteEvent>> GetFavouritesAsync()
    {
        SQLiteAsyncConnection db = await GetConnectionAsync();
        return await db.Table<FavouriteEvent>().OrderByDescending(f => f.CreatedAt).ToListAsync();
    }

    public static async Task<bool> IsFavouriteAsync(string eventId)
    {
        SQLiteAsyncConnection db = await GetConnectionAsync();
        FavouriteEvent? favourite = await db.FindAsync<FavouriteEvent>(eventId);
        return favourite != null;
    }

    public static async Task AddFavouriteAsync(Event ev)
    {
        SQLiteAsyncConnection db = await GetConnectionAsync();
        FavouriteEvent favourite = new FavouriteEvent
        {
            EventId = ev.Id,
            EventName = ev.Name,
            EventDate = ev.Date,
            CreatedAt = DateTime.Now
        };
        await db.InsertOrReplaceAsync(favourite);
    }

    public static async Task RemoveFavouriteAsync(string eventId)
    {
        SQLiteAsyncConnection db = await GetConnectionAsync();
        await db.DeleteAsync<FavouriteEvent>(eventId);
    }

    // One query instead of one per event
    public static async Task MarkFavouritesAsync(List<Event> events)
    {
        List<FavouriteEvent> favourites = await GetFavouritesAsync();
        HashSet<string> favouriteIds = new HashSet<string>();
        foreach (FavouriteEvent favourite in favourites)
        {
            favouriteIds.Add(favourite.EventId);
        }
        foreach (Event ev in events)
        {
            ev.IsFavourite = favouriteIds.Contains(ev.Id);
        }
    }
}
