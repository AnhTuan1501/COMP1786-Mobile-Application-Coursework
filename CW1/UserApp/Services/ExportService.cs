using System.Text;
using UserApp.Models;

namespace UserApp.Services;

/// <summary>
/// Creative feature: exports an event's schedule as plain text (same format as the admin app),
/// keeps a copy on the phone and opens the share sheet.
/// </summary>
public static class ExportService
{
    /// <summary>Sessions must already be sorted by time.</summary>
    public static string BuildSchedule(Event ev, List<Session> sessions)
    {
        StringBuilder text = new StringBuilder();
        text.AppendLine(ev.Name);
        text.AppendLine(ev.Date + " · " + ev.Location + " · Organiser: " + ev.Organiser);
        text.AppendLine();

        foreach (Session session in sessions)
        {
            string line = session.Time + " — " + session.Type + " — " + session.Name;
            if (session.Room != "")
            {
                line += " — " + session.Room;
            }
            if (session.Speaker != "")
            {
                line += " (" + session.Speaker + ")";
            }
            text.AppendLine(line);
        }

        text.AppendLine();
        text.Append(sessions.Count + " session(s)");
        return text.ToString();
    }

    /// <summary>Saves the schedule as a .txt file and shares it. Returns the saved file name.</summary>
    public static async Task<string> ExportScheduleAsync(Event ev, List<Session> sessions)
    {
        string schedule = BuildSchedule(ev, sessions);

        string fileName = "schedule_" + ev.Id + ".txt";
        string path = Path.Combine(FileSystem.AppDataDirectory, fileName);
        await File.WriteAllTextAsync(path, schedule);

        await Share.Default.RequestAsync(new ShareTextRequest
        {
            Title = "Share schedule",
            Subject = "Schedule: " + ev.Name,
            Text = schedule
        });
        return fileName;
    }
}
