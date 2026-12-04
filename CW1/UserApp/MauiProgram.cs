using Microsoft.Extensions.Logging;

namespace UserApp;

public static class MauiProgram
{
	public static MauiApp CreateMauiApp()
	{
		var builder = MauiApp.CreateBuilder();
		builder
			.UseMauiApp<App>()
			.ConfigureFonts(fonts =>
			{
				fonts.AddFont("OpenSans-Regular.ttf", "OpenSansRegular");
				fonts.AddFont("OpenSans-Semibold.ttf", "OpenSansSemibold");
			});

#if ANDROID
		// Display only: remove the default Android underline inside the search box
		Microsoft.Maui.Handlers.SearchBarHandler.Mapper.AppendToMapping("NoUnderline", (handler, view) =>
		{
			var context = handler.PlatformView.Context;
			int plateId = context?.Resources?.GetIdentifier("search_plate", "id", context.PackageName) ?? 0;
			handler.PlatformView.FindViewById(plateId)?.SetBackgroundColor(Android.Graphics.Color.Transparent);
		});
#endif

#if DEBUG
		builder.Logging.AddDebug();
#endif

		return builder.Build();
	}
}
