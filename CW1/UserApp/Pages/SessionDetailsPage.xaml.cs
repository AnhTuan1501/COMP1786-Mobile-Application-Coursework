using UserApp.Models;

namespace UserApp.Pages;

public partial class SessionDetailsPage : ContentPage
{
    public SessionDetailsPage(Session session, string eventName)
    {
        InitializeComponent();
        BindingContext = session;

        eventLabel.Text = eventName;
        speakerLabel.Text = OrNotProvided(session.Speaker);
        roomLabel.Text = OrNotProvided(session.Room);
        descriptionLabel.Text = OrNotProvided(session.Description);
    }

    private static string OrNotProvided(string value)
    {
        return string.IsNullOrWhiteSpace(value) ? "Not provided" : value;
    }
}
