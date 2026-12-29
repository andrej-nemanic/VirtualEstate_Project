# VirtualEstate Android Application (PORA 2026/2027)

Mobilna aplikacija za digitalni dvojček **VirtualEstate** (Android Views + ViewBinding + Material 3 + OkHttp).

## Struktura navigacije

Aplikacija uporablja arhitekturo ene aktivnosti (`MainActivity`) s spodnjo navigacijo (`BottomNavigationView`) in štirimi glavnimi zavihki:

1. **Senzorji** (`SensorsFragment`) — pregled in vklop zajema podatkov s senzorjev naprave
2. **Dogodki** (`EventsFragment`) — objavljanje poljubnih dogodkov pod izbrano temo z lokacijo
3. **Simulacija** (`SimulationFragment`) — simulirano pošiljanje podatkov na strežnik
4. **Nastavitve** (`SettingsFragment`) — stanje računa, preverjanje seje/strežnika, odjava in informacije o aplikaciji
5. **Prijava** (`LoginFragment`) — prijava v strežnik `WebService` prek OkHttp (`POST /api/users/login`)

## Omrežna plast (OkHttp) in prijava

- `VirtualEstateApiClient` (`network/VirtualEstateApiClient.kt`): OkHttp odjemalec s podporo za `POST /api/users/login`, `GET /api/users/me`, `GET /health` ter splošno metodo `postJson(...)` za prihodnje objave senzorjev in dogodkov.
- `AuthInterceptor` (`network/AuthInterceptor.kt`): samodejno dodaja glavo `Authorization: Bearer <token>` ter ob odgovoru `HTTP 401` na zaščitenih končnih točkah izbriše poteklo sejo.
- `SessionManager` + `SharedPreferencesSessionStorage`: trajno shranjevanje JWT žetona, uporabniškega profila in naslova strežnika (privzeto `http://68.210.138.100:3000`, z možnostjo hitrega preklopa na emulator `http://10.0.2.2:3000`).

## Zagon in gradnja

```bash
cd AndroidApplication
./gradlew assembleDebug
./gradlew testDebugUnitTest
```
