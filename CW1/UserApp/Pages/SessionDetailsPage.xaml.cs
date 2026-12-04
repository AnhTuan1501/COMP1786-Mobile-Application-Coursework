using UserApp.Models;

namespace UserApp.Pages;

/// <summary>
/// Full details of one session.
/// </summary>
public partial class SessionDetailsPage : ContentPage
{
    public SessionDetailsPage(Session session, string eventName)
    {
        InitializeComponent();
        BindingContext = session;

        eventLabel.Text = eventName;
        speakerLabel.Text = "Speaker: " + OrNotProvided(session.Speaker);
        roomLabel.Text = "Room: " + OrNotProvided(session.Room);
        descriptionLabel.Text = "Description: " + OrNotProvided(session.Description);
    }

    private static string OrNotProvided(string value)
    {
        return string.IsNullOrWhiteSpace(value) ? "Not provided" : value;
    }
}
