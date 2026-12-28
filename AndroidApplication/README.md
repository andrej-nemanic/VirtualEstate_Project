# VirtualEstate Android Application (PORA 2026/2027)

Mobilna aplikacija za digitalni dvojček **VirtualEstate** (Android Views + ViewBinding + Material 3).

## Struktura navigacije

Aplikacija uporablja arhitekturo ene aktivnosti (`MainActivity`) s spodnjo navigacijo (`BottomNavigationView`) in štirimi glavnimi zavihki:

1. **Senzorji** (`SensorsFragment`) — pregled in vklop zajema podatkov s senzorjev naprave
2. **Dogodki** (`EventsFragment`) — objavljanje poljubnih dogodkov pod izbrano temo z lokacijo
3. **Simulacija** (`SimulationFragment`) — simulirano pošiljanje podatkov na strežnik
4. **Nastavitve** (`SettingsFragment`) — stanje računa, naslov strežnika in informacije o aplikaciji
5. **Prijava** (`LoginFragment`) — zaslon za prijavo (osnova za integracijo OkHttp v `SCRUM-111`)

## Zagon in gradnja

```bash
cd AndroidApplication
./gradlew assembleDebug
./gradlew testDebugUnitTest
```
