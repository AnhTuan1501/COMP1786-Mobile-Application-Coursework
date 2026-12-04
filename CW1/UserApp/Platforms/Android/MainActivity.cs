using Android.App;
using Android.Content.PM;
using Android.Content.Res;
using Android.OS;
using AndroidX.Core.View;

namespace UserApp;

[Activity(Theme = "@style/Maui.SplashTheme", MainLauncher = true, LaunchMode = LaunchMode.SingleTop, ConfigurationChanges = ConfigChanges.ScreenSize | ConfigChanges.Orientation | ConfigChanges.UiMode | ConfigChanges.ScreenLayout | ConfigChanges.SmallestScreenSize | ConfigChanges.Density)]
public class MainActivity : MauiAppCompatActivity
{
    // Display only: dark status bar icons on the light ivory top bar (light icons in dark mode)
    protected override void OnCreate(Bundle? savedInstanceState)
    {
        base.OnCreate(savedInstanceState);
        if (Window != null)
        {
            bool darkMode = (Resources?.Configuration?.UiMode & UiMode.NightMask) == UiMode.NightYes;
            WindowCompat.GetInsetsController(Window, Window.DecorView).AppearanceLightStatusBars = !darkMode;
        }
    }
}
