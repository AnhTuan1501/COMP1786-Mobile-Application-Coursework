using UserApp.Models;
using UserApp.Services;

namespace UserApp.Pages;

public partial class SearchPage : ContentPage
{
    private List<Event> allEvents = new List<Event>();

    public SearchPage()
    {
        InitializeComponent();
    }

    protected override async void OnAppearing()
    {
        base.OnAppearing();
        try
        {
            allEvents = await FirebaseService.GetEventsAsync();
            await LocalDatabaseService.MarkFavouritesAsync(allEvents);
            emptyLabel.Text = "No events found";
        }
        catch (FirebaseException ex)
        {
            allEvents = new List<Event>();
            emptyLabel.Text = ex.Message;
        }
        ApplyFilters();
    }

    private void OnSearchChanged(object? sender, TextChangedEventArgs e)
    {
        ApplyFilters();
    }

    private void OnDateFilterChanged(object? sender, CheckedChangedEventArgs e)
    {
        ApplyFilters();
    }

    private void OnDateSelected(object? sender, DateChangedEventArgs e)
    {
        dateCheckBox.IsChecked = true;
        ApplyFilters();
    }

    private void ApplyFilters()
    {
        string searchText = (nameSearchBar.Text ?? "").Trim();
        bool filterByDate = dateCheckBox.IsChecked;
        DateTime chosenDate = datePicker.Date ?? DateTime.Today;

        List<Event> results = new List<Event>();
        foreach (Event ev in allEvents)
        {
            bool nameMatches = searchText == "" || ev.Name.Contains(searchText, StringComparison.OrdinalIgnoreCase);
            bool dateMatches = !filterByDate || ev.DateValue.Date == chosenDate.Date;
            if (nameMatches && dateMatches)
            {
                results.Add(ev);
            }
        }

        resultsList.ItemsSource = results;
        if (searchText == "" && !filterByDate)
        {
            resultLabel.Text = "All events (" + results.Count + ")";
        }
        else
        {
            resultLabel.Text = results.Count + " matching event(s)";
        }
    }

    private async void OnEventSelected(object? sender, SelectionChangedEventArgs e)
    {
        Event? selected = e.CurrentSelection.FirstOrDefault() as Event;
        if (selected == null)
        {
            return;
        }
        resultsList.SelectedItem = null;
        await Navigation.PushAsync(new EventDetailsPage(selected));
    }
}
