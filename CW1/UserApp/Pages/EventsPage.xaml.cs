using UserApp.Models;
using UserApp.Services;

namespace UserApp.Pages;

/// <summary>
/// First tab: all events published by the admin app, loaded from Firebase.
/// </summary>
public partial class EventsPage : ContentPage
{
    private bool loadedOnce = false;

    public EventsPage()
    {
        InitializeComponent();
    }

    protected override async void OnAppearing()
    {
        base.OnAppearing();
        // Download the first time; afterwards use the cached data (favourite stars may have changed)
        await LoadEventsAsync(!loadedOnce);
    }

    private async void OnRefreshing(object? sender, EventArgs e)
    {
        await LoadEventsAsync(true);
        refreshView.IsRefreshing = false;
    }

    private async void OnRetryClicked(object? sender, EventArgs e)
    {
        await LoadEventsAsync(true);
    }

    private async Task LoadEventsAsync(bool forceRefresh)
    {
        try
        {
            List<Event> events = await FirebaseService.GetEventsAsync(forceRefresh);
            await LocalDatabaseService.MarkFavouritesAsync(events);

            errorPanel.IsVisible = false;
            loadedOnce = true;
            emptyLabel.Text = "No events have been published yet.";
            countLabel.Text = events.Count == 1 ? "1 event" : events.Count + " events";
            // A new list object makes the CollectionView redraw the favourite stars
            eventsList.ItemsSource = new List<Event>(events);
        }
        catch (FirebaseException ex)
        {
            errorLabel.Text = ex.Message;
            errorPanel.IsVisible = true;
            emptyLabel.Text = "";
            countLabel.Text = "";
        }
    }

    /// <summary>
    /// Lets the user choose a QR code image, reads the Session ID from it,
    /// looks the session up in Firebase and opens its details.
    /// </summary>
    private async void OnScanQrClicked(object? sender, EventArgs e)
    {
        FileResult? file;
        try
        {
            file = await FilePicker.Default.PickAsync(new PickOptions
            {
                PickerTitle = "Choose a QR code image",
                FileTypes = FilePickerFileType.Images
            });
        }
        catch (Exception)
        {
            await DisplayAlertAsync("QR code", "The image could not be opened.", "OK");
            return;
        }
        if (file == null)
        {
            return; // the user cancelled
        }

        string? qrText;
        using (Stream stream = await file.OpenReadAsync())
        {
            qrText = QrService.DecodeQrImage(stream);
        }

        if (qrText == null)
        {
            await DisplayAlertAsync("QR code", "No QR code was found in this image.", "OK");
            return;
        }
        if (!QrService.IsSessionId(qrText))
        {
            await DisplayAlertAsync("QR code", "This QR code (\"" + qrText + "\") is not a Conference Events session code.", "OK");
            return;
        }

        try
        {
            Session? session = await FirebaseService.GetSessionAsync(qrText);
            if (session == null)
            {
                await DisplayAlertAsync("QR code", "Session " + qrText + " was not found. It may have been removed by the organiser.", "OK");
                return;
            }
            Event? ev = await FirebaseService.GetEventAsync(session.EventId);
            string eventName = ev != null ? ev.Name : "";
            await Navigation.PushAsync(new SessionDetailsPage(session, eventName));
        }
        catch (FirebaseException ex)
        {
            await DisplayAlertAsync("QR code", ex.Message, "OK");
        }
    }

    private async void OnEventSelected(object? sender, SelectionChangedEventArgs e)
    {
        Event? selected = e.CurrentSelection.FirstOrDefault() as Event;
        if (selected == null)
        {
            return;
        }
        eventsList.SelectedItem = null; // so the same event can be tapped again later
        await Navigation.PushAsync(new EventDetailsPage(selected));
    }
}
