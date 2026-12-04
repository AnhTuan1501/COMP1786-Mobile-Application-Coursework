using UserApp.Models;
using UserApp.Services;

namespace UserApp.Pages;

/// <summary>
/// Third tab: the user's favourite events. The favourite ids come from the local SQLite
/// database; the event details come from Firebase.
/// </summary>
public partial class FavouritesPage : ContentPage
{
    public FavouritesPage()
    {
        InitializeComponent();
    }

    protected override async void OnAppearing()
    {
        base.OnAppearing();
        await LoadFavouritesAsync();
    }

    private async Task LoadFavouritesAsync()
    {
        List<FavouriteEvent> favourites = await LocalDatabaseService.GetFavouritesAsync();

        // Try to get the latest event data from the cloud; favourites still show without it
        List<Event> cloudEvents = new List<Event>();
        try
        {
            cloudEvents = await FirebaseService.GetEventsAsync();
            messageLabel.IsVisible = false;
        }
        catch (FirebaseException ex)
        {
            messageLabel.Text = ex.Message;
            messageLabel.IsVisible = true;
        }

        List<Event> items = new List<Event>();
        foreach (FavouriteEvent favourite in favourites)
        {
            Event? cloudEvent = FindEvent(cloudEvents, favourite.EventId);
            if (cloudEvent != null)
            {
                cloudEvent.IsFavourite = true;
                items.Add(cloudEvent);
            }
            else
            {
                // Not in the cloud (deleted by the admin, or we are offline): show the saved name and date
                items.Add(new Event
                {
                    Id = favourite.EventId,
                    Name = favourite.EventName,
                    Date = favourite.EventDate,
                    Organiser = cloudEvents.Count > 0 ? "No longer available" : "Details need an internet connection",
                    IsFavourite = true,
                    IsAvailable = false
                });
            }
        }

        countLabel.Text = items.Count == 1 ? "1 favourite event" : items.Count + " favourite events";
        favouritesList.ItemsSource = items;
    }

    private static Event? FindEvent(List<Event> events, string eventId)
    {
        foreach (Event ev in events)
        {
            if (ev.Id == eventId)
            {
                return ev;
            }
        }
        return null;
    }

    private async void OnFavouriteSelected(object? sender, SelectionChangedEventArgs e)
    {
        Event? selected = e.CurrentSelection.FirstOrDefault() as Event;
        if (selected == null)
        {
            return;
        }
        favouritesList.SelectedItem = null;

        if (selected.IsAvailable)
        {
            await Navigation.PushAsync(new EventDetailsPage(selected));
            return;
        }

        // The event cannot be opened, so offer to remove it
        bool remove = await DisplayAlertAsync("Event not available",
            "\"" + selected.Name + "\" can't be shown right now. Remove it from your favourites?",
            "Remove", "Keep");
        if (remove)
        {
            await LocalDatabaseService.RemoveFavouriteAsync(selected.Id);
            await LoadFavouritesAsync();
        }
    }
}
