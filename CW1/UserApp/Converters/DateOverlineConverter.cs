using System.Globalization;

namespace UserApp.Converters;

// Display only: turns a stored date "15/03/2027" into "15 MAR 2027" for the card overline
public class DateOverlineConverter : IValueConverter
{
    public object? Convert(object? value, Type targetType, object? parameter, CultureInfo culture)
    {
        string text = value as string ?? "";
        DateTime date;
        if (DateTime.TryParseExact(text, "dd/MM/yyyy", CultureInfo.InvariantCulture, DateTimeStyles.None, out date))
        {
            return date.ToString("dd MMM yyyy", CultureInfo.InvariantCulture).ToUpperInvariant();
        }
        return text;
    }

    public object? ConvertBack(object? value, Type targetType, object? parameter, CultureInfo culture)
    {
        throw new NotSupportedException();
    }
}
