using System.Text.RegularExpressions;
using ZXing;
using ZXing.Common;
using ZXing.QrCode;

namespace UserApp.Services;

/// <summary>
/// Creative feature: reads the Session ID from a QR code image made by the admin app.
/// Decoding uses the ZXing.Net library (https://github.com/micjahn/ZXing.Net).
/// The app is built for Android only, so Android's BitmapFactory is used to read the image pixels.
/// </summary>
public static class QrService
{
    /// <summary>
    /// Returns the text inside the QR code, or null if no QR code could be found in the image.
    /// </summary>
    public static string? DecodeQrImage(Stream imageStream)
    {
        Android.Graphics.Bitmap? bitmap = Android.Graphics.BitmapFactory.DecodeStream(imageStream);
        if (bitmap == null)
        {
            return null; // not an image
        }

        int width = bitmap.Width;
        int height = bitmap.Height;
        int[] pixels = new int[width * height];
        bitmap.GetPixels(pixels, 0, width, 0, 0, width, height);
        bitmap.Recycle();

        // ZXing works on brightness values, so turn each ARGB pixel into one grey byte
        byte[] grey = new byte[width * height];
        for (int i = 0; i < pixels.Length; i++)
        {
            int red = (pixels[i] >> 16) & 0xFF;
            int green = (pixels[i] >> 8) & 0xFF;
            int blue = pixels[i] & 0xFF;
            grey[i] = (byte)((red * 30 + green * 59 + blue * 11) / 100);
        }

        LuminanceSource source = new RGBLuminanceSource(grey, width, height, RGBLuminanceSource.BitmapFormat.Gray8);
        BinaryBitmap binaryBitmap = new BinaryBitmap(new HybridBinarizer(source));
        Dictionary<DecodeHintType, object> hints = new Dictionary<DecodeHintType, object>
        {
            { DecodeHintType.TRY_HARDER, true }
        };

        try
        {
            Result result = new QRCodeReader().decode(binaryBitmap, hints);
            return result?.Text;
        }
        catch (ReaderException)
        {
            return null; // no QR code found
        }
    }

    /// <summary>True for Session IDs made by the admin app, e.g. S-0003.</summary>
    public static bool IsSessionId(string text)
    {
        return Regex.IsMatch(text, @"^S-\d{4,}$");
    }
}
