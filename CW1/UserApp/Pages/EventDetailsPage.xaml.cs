using UserApp.Models;
using UserApp.Services;

namespace UserApp.Pages;

/// <summary>
/// All details of one event, its sessions and the favourite button.
/// The event is passed in from the previous page.
/// </summary>
public partial class EventDetailsPage : ContentPage
{
    private readonly Event currentEvent;

    public EventDetailsPage(Event ev)
    {
        InitializeComponent();
        currentEvent = ev;
        BindingContext = currentEvent;

        // Optional fields show "Not provided" when empty
        descriptionLabel.Text = "Description: " + OrNotProvided(ev.Description);
        emailLabel.Text = "Contact email: " + OrNotProvided(ev.ContactEmail);
        phoneLabel.Text = "Contact phone: " + OrNotProvided(ev.ContactPhone);
    }

    private static string OrNotProvided(string value)
    {
        return string.IsNullOrWhiteSpace(value) ? "Not provided" : value;
    }

    protected override async void OnAppearing()
    {
        base.OnAppearing();
        currentEvent.IsFavourite = await LocalDatabaseService.IsFavouriteAsync(currentEvent.Id);
        UpdateFavouriteButton();
        await LoadSessionsAsync();
    }

    private async Task LoadSessionsAsync()
    {
        try
        {
            List<Session> sessions = await FirebaseService.GetSessionsForEventAsync(currentEvent.Id);
            BindableLayout.SetItemsSource(sessionsList, sessions);
            sessionsHeader.Text = "Sessions (" + sessions.Count + ")";
            sessionsMessage.Text = "This event has no sessions yet.";
            sessionsMessage.IsVisible = sessions.Count == 0;
        }
        catch (FirebaseException ex)
        {
            sessionsMessage.Text = ex.Message;
            sessionsMessage.IsVisible = true;
        }
    }

    private void UpdateFavouriteButton()
    {
        favouriteButton.Text = currentEvent.IsFavourite ? "★  Remove from favourites" : "☆  Add to favourites";
    }

    private async void OnFavouriteClicked(object? sender, EventArgs e)
    {
        if (currentEvent.IsFavourite)
        {
            await LocalDatabaseService.RemoveFavouriteAsync(currentEvent.Id);
            currentEvent.IsFavourite = false;
        }
        else
        {
            await LocalDatabaseService.AddFavouriteAsync(currentEvent);
            currentEvent.IsFavourite = true;
        }
        UpdateFavouriteButton();
    }

    // Creative feature: share the event's schedule as text
    private async void OnExportClicked(object? sender, EventArgs e)
    {
        try
        {
            List<Session> sessions = await FirebaseService.GetSessionsForEventAsync(currentEvent.Id);
            if (sessions.Count == 0)
            {
                await DisplayAlertAsync("Export schedule", "This event has no sessions yet, so there is no schedule to export.", "OK");
                return;
            }
            await ExportService.ExportScheduleAsync(currentEvent, sessions);
        }
        catch (FirebaseException ex)
        {
            await DisplayAlertAsync("Export schedule", ex.Message, "OK");
        }
        catch (Exception)
        {
            await DisplayAlertAsync("Export schedule", "The schedule could not be exported. Please try again.", "OK");
        }
    }

    private async void OnSessionTapped(object? sender, TappedEventArgs e)
    {
        Border? card = sender as Border;
        Session? session = card?.BindingContext as Session;
        if (session != null)
        {
            await Navigation.PushAsync(new SessionDetailsPage(session, currentEvent.Name));
        }
    }
}
