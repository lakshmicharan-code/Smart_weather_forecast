# SmartWeather

A desktop weather app built with **Java Swing**, **OpenWeatherMap** and **MySQL**, with a Cyberpunk neon interface.

## Features
- Current weather: temperature, feels-like, description, humidity, wind, pressure, visibility, weather icon
- Hourly forecast (next 24 hours) and 5-day forecast with min/max temperature bars
- Search any city, with clear messages for invalid cities, empty input, no internet, bad API key and rate limits
- Favourite cities (saved in MySQL)
- Search history and saved weather readings (MySQL)
- Dark and light themes, sidebar navigation
- Missing API values are shown as N/A, never made up

## Technologies
Java 17+, Swing, org.json, MySQL + JDBC (Connector/J), OpenWeatherMap API, Eclipse IDE

## Screenshots
![Dashboard](screenshots/dashboard.png)
![Forecast](screenshots/forecast.png)
![Favourites](screenshots/favourites.png)
![History](screenshots/history.png)

## Setup
1. Install JDK 17+, Eclipse and MySQL Server.
2. Get a free API key at https://openweathermap.org/api (new keys can take up to 2 hours to activate).
3. Create the database tables by running `database/schema.sql` in MySQL Workbench.
4. Copy `config.properties.example` to `config.properties` (project root) and fill in your values:
   ```properties
   api.key=YOUR_API_KEY
   db.url=jdbc:mysql://localhost:3306/smartweather
   db.user=root
   db.password=YOUR_MYSQL_PASSWORD
   ```
5. Import the project in Eclipse, make sure the jars in `lib/` are on the Build Path, then run `com.smartweather.app.SmartWeatherApp`.

`config.properties` is ignored by Git. Never upload your API key or passwords.

## Project structure
```
SmartWeather/
├── src/
│   ├── api/        OpenWeatherMap requests and errors
│   ├── model/      WeatherData, ForecastData
│   ├── database/   JDBC code (Db, FavoriteDao, HistoryDao, ObservationDao)
│   ├── ui/         Swing screens and Theme
│   ├── util/       Config, IconLoader
│   └── com/smartweather/app/   SmartWeatherApp (main class)
├── lib/            org.json, MySQL Connector/J
├── database/       schema.sql
├── screenshots/
└── config.properties.example
```

## Notes
The free OpenWeatherMap plan provides a 5-day forecast in 3-hour steps, so the app shows 5 days.

## Future improvements
- Temperature charts and daily comparisons
- Multiple-city comparison
- Air quality, UV index and weather alerts
- Automatic refresh and unit conversion (°C / °F)
- Use the current location