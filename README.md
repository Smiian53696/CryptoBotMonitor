# CryptoBotMonitor

Aplikacja mobilna na Androida z botem do monitorowania rynku kryptowalut i systemem powiadomień o zmianach cen. Projekt został zrealizowany w ramach pracy inżynierskiej na kierunku Informatyka.

## Funkcjonalności

- Rejestracja, logowanie i wylogowanie użytkownika.
- Lista kryptowalut z cenami w USD i zmianami cen w ciągu 24 godzin.
- Wyszukiwanie kryptowalut według nazwy lub symbolu oraz lista ulubionych.
- Szczegóły kryptowaluty, statystyki i interaktywny wykres historyczny (1, 7, 30 lub 90 dni).
- Alerty cenowe z warunkiem powyżej lub poniżej wskazanej ceny, podział na aktywne i wykonane.
- Okresowe oraz ręczne sprawdzanie alertów i lokalne powiadomienia Android.
- Bot tekstowy do pobierania informacji rynkowych i zarządzania alertami.
- Profil użytkownika ze statystykami i dostępem do ustawień powiadomień.

## Interfejs aplikacji

Poniższe zrzuty przedstawiają aplikację w trakcie końcowych etapów rozwoju. Widoczne ceny są przykładowymi danymi z chwili wykonania zrzutu.

| Logowanie | Rynek | Szczegóły i wykres |
| :---: | :---: | :---: |
| <img src="docs/screenshots/login.png" width="230" alt="Logowanie"> | <img src="docs/screenshots/market.png" width="230" alt="Rynek kryptowalut"> | <img src="docs/screenshots/chart.png" width="230" alt="Wykres ceny"> |

| Ulubione | Alerty | CryptoBot |
| :---: | :---: | :---: |
| <img src="docs/screenshots/favorites.png" width="230" alt="Ulubione"> | <img src="docs/screenshots/alerts.png" width="230" alt="Alerty cenowe"> | <img src="docs/screenshots/bot.png" width="230" alt="Bot tekstowy"> |

[Projekt interfejsu w Figma](https://www.figma.com/design/yBt3cnGbCxpXiykJGp9DXQ/CryptoBotMonitor-%E2%80%93-UI-UX-Design?node-id=0-1)

## Technologie

| Technologia | Zastosowanie |
| --- | --- |
| Kotlin, Jetpack Compose | Logika aplikacji i interfejs użytkownika |
| MVVM, StateFlow, Coroutines | Zarządzanie stanem i operacje asynchroniczne |
| Retrofit, OkHttp, Gson | Komunikacja HTTP i przetwarzanie JSON |
| CoinGecko API | Dane rynkowe i historyczne |
| Firebase Authentication | Zarządzanie kontami |
| Cloud Firestore | Przechowywanie alertów i ulubionych kryptowalut |
| WorkManager | Okresowe sprawdzanie warunków alertów |
| JUnit | Testy jednostkowe |
| MockWebServer | Testy komunikacji z API i repozytorium |
| Firebase Emulator Suite | Testy integracyjne i reguły bezpieczeństwa |
| Jetpack Compose UI Test | Automatyczne testy interfejsu użytkownika |
| Postman | Testowanie zewnętrznego API |

## Architektura

Aplikacja wykorzystuje wzorzec MVVM oraz podział na warstwy. Zależności są przekazywane przez konstruktory, co pozwala zastępować repozytoria ich wersjami testowymi.

```mermaid
flowchart TD
    UI[Jetpack Compose] --> VM[ViewModel / StateFlow]
    VM --> R[Repozytoria]
    VM --> D[Logika domenowa i walidacja]
    R --> API[Retrofit / CoinGecko API]
    R --> FB[Firebase Authentication / Firestore]
    W[WorkManager] --> R
    W --> FB
    W --> N[Powiadomienia Android]
```

Główne pakiety kodu:

```text
com.example.cryptobotmonitor/
├── data/          # API, modele, repozytoria, autoryzacja
├── domain/        # Logika biznesowa
├── presentation/  # Ekrany i ViewModel
├── notification/  # Obsługa powiadomień
├── worker/        # Monitorowanie cen w tle
├── validation/    # Walidacja danych
├── utils/         # Funkcje pomocnicze
└── ui/            # Motyw i komponenty interfejsu
```

## Komendy bota

| Komenda | Działanie |
| --- | --- |
| `pomoc` | Lista dostępnych komend |
| `cena btc` | Aktualna cena Bitcoin |
| `info bitcoin` | Szczegółowe informacje |
| `top wzrosty` / `top spadki` | Największe zmiany wśród pobranych kryptowalut |
| `moje ulubione` | Lista ulubionych |
| `alert btc powyżej 70000` | Utworzenie alertu |
| `alert eth poniżej 1500` | Utworzenie alertu |
| `moje alerty` | Wszystkie alerty |
| `aktywne alerty` / `wykonane alerty` | Alerty według statusu |
| `usuń alert btc` | Usunięcie alertów dla Bitcoin |

Bot korzysta z parsera komend tekstowych; nie jest modelem generatywnej sztucznej inteligencji.

## Monitorowanie i bezpieczeństwo

WorkManager planuje okresowe sprawdzanie cen w interwale 15 minut. Po spełnieniu warunku alertu aplikacja podejmuje próbę wygenerowania powiadomienia. Po pomyślnym wykonaniu tej operacji alert zostaje oznaczony jako wykonany. Możliwe jest także ręczne uruchomienie sprawdzania.

Dane użytkowników chronią reguły Firestore ograniczające dostęp do własnych dokumentów i sprawdzające poprawność zapisywanych danych.

Aplikacja wykorzystuje pamięć podręczną danych rynkowych oraz historycznych. Czas ważności danych rynkowych wynosi 60 sekund, natomiast danych historycznych 300 sekund. Zastosowano również mechanizm czasowej blokady kolejnych zapytań po otrzymaniu odpowiedzi HTTP 429.

## Testowanie

W trakcie rozwoju aplikacji przeprowadzono testy jednostkowe, integracyjne, instrumentalne, testy interfejsu użytkownika, testy reguł bezpieczeństwa Cloud Firestore oraz testy zewnętrznego API w narzędziu Postman.

### Wyniki testów

Poniższa tabela przedstawia wyniki uzyskane podczas osobnych uruchomień poszczególnych zestawów testów.

| Zakres | Wynik |
| --- | ---: |
| Logika biznesowa, walidacja i formatowanie | 210/210 |
| ViewModel | 160/160 |
| Standardowy test JUnit | 1/1 |
| CoinGecko API – MockWebServer | 20/20 |
| CoinRepository – cache i błędy HTTP | 30/30 |
| Połączenie z emulatorami Firebase (Android) | 2/2 |
| Standardowy test instrumentalny | 1/1 |
| Reguły bezpieczeństwa Firestore | 30/30 |
| Automatyczne testy UI – Jetpack Compose | 4/4 |
| **Razem – testy projektu** | **458/458** |
| Sprawdzenia odpowiedzi API – Postman | 27/27 |
| **Łącznie** | **485/485** |

Ostatni udokumentowany wspólny przebieg testów JVM zakończył się wynikiem 421/421 w dniu 27.11.2026. Testy Android, reguł bezpieczeństwa Firestore oraz testy API w Postman uruchamiano osobno.

Wykonano również końcowe testowanie ręczne aplikacji. Przedstawione wyniki nie oznaczają pełnego pokrycia kodu.

### Automatyczne testy interfejsu użytkownika

Testy interfejsu użytkownika wykonano 29.11.2026 z wykorzystaniem Jetpack Compose UI Test na emulatorze Android API 36.1.

| Nazwa testu | Zakres | Wynik |
| --- | --- | --- |
| `loginScreen_isDisplayed` | Wyświetlanie elementów ekranu logowania | PASS |
| `loginScreen_enterCredentials` | Wprowadzanie adresu e-mail i hasła | PASS |
| `loginScreen_registerButtonClick` | Wywołanie funkcji przejścia do rejestracji | PASS |
| `registerScreen_isDisplayed` | Wyświetlanie elementów ekranu rejestracji | PASS |
| **Razem** | | **4/4** |

Podczas testowania wykorzystano testową implementację repozytorium uwierzytelniania. Pozwoliło to sprawdzić działanie interfejsu bez konieczności tworzenia rzeczywistych kont użytkowników w Firebase.

Kod testów znajduje się w pliku:

[LoginScreenTest.kt](app/src/androidTest/java/com/example/cryptobotmonitor/ui/LoginScreenTest.kt)

### Testowanie API w Postman

W celu sprawdzenia komunikacji z zewnętrznym źródłem danych przygotowano kolekcję `CryptoBotMonitor API Tests`, zawierającą 6 zapytań HTTP GET oraz 27 automatycznych sprawdzeń odpowiedzi CoinGecko API.

Sprawdzono kody odpowiedzi HTTP, format JSON, strukturę danych, identyfikatory kryptowalut, wartości cen oraz chronologiczną kolejność danych historycznych.

| Scenariusz | Kod HTTP | Wynik |
| --- | ---: | ---: |
| Pobieranie listy kryptowalut | 200 | 4/4 |
| Pobieranie danych Bitcoin | 200 | 5/5 |
| Pobieranie danych kilku kryptowalut | 200 | 5/5 |
| Historia cen Bitcoin – 7 dni | 200 | 5/5 |
| Historia cen Bitcoin – 30 dni | 200 | 5/5 |
| Nieprawidłowy identyfikator kryptowaluty | 404 | 3/3 |
| **Razem** | | **27/27** |

Podczas pierwszego wspólnego uruchomienia kolekcji uzyskano wynik 26/27. Ostatnie zapytanie zwróciło kod HTTP 429 zamiast oczekiwanego kodu HTTP 404 z powodu ograniczenia liczby zapytań przez dostawcę API.

Po zwiększeniu odstępu pomiędzy zapytaniami z 2 do 10 sekund ponownie uruchomiono całą kolekcję. Wszystkie sprawdzenia zakończyły się wynikiem pozytywnym.

Wyniki końcowego uruchomienia kolekcji z dnia 29.11.2026:

| Parametr | Wynik |
| --- | --- |
| Liczba zapytań HTTP | 6 |
| Liczba automatycznych sprawdzeń | 27 |
| Zaliczone | 27 |
| Niezaliczone | 0 |
| Pominięte | 0 |
| Czas wykonania | 1 min 2 s |
| Średni czas odpowiedzi API | 174 ms |

Otrzymanie odpowiedzi HTTP 429 podczas pierwszego uruchomienia potwierdziło występowanie ograniczeń zewnętrznego API. Jest to dodatkowe uzasadnienie zastosowania pamięci podręcznej i mechanizmu czasowego wstrzymywania zapytań w aplikacji.

[Kolekcja testów Postman](postman/CryptoBotMonitor.postman_collection.json)

<details>
<summary>Raporty z testów</summary>

![Raport JUnit – 421 testów](docs/screenshots/junit.png)

![Raport połączenia Firebase – 2 testy](docs/screenshots/firebase-connection.png)

</details>

## Uruchomienie projektu

### Wymagania

- Android Studio.
- JDK zgodny z wykorzystywaną wersją Gradle i Android Gradle Plugin (podczas rozwoju używano JDK 21).
- Android SDK 36.
- Urządzenie lub emulator z Androidem 8.0 (API 26) lub nowszym.
- Projekt Firebase z usługami Authentication oraz Cloud Firestore.
- Firebase CLI i Node.js do uruchomienia testów emulatorów Firebase.
- Postman do testowania zewnętrznego API.

### Konfiguracja aplikacji

1. Sklonuj repozytorium:

```powershell
git clone https://github.com/Smiian53696/CryptoBotMonitor.git
cd CryptoBotMonitor
```

2. Otwórz projekt w Android Studio.

3. Skonfiguruj projekt Firebase: Authentication (Email/Password) i Cloud Firestore.

4. Dodaj właściwy plik `google-services.json` do katalogu `app/`, zgodny z identyfikatorem aplikacji `com.example.cryptobotmonitor`.

5. Wdróż reguły z pliku `firestore.rules` do własnego projektu Firebase.

6. Zsynchronizuj Gradle i uruchom konfigurację `app` na urządzeniu lub emulatorze.

### Budowanie aplikacji

```powershell
.\gradlew.bat :app:assembleDebug
```

### Testy jednostkowe i integracyjne JVM

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Raport HTML:

```powershell
start app\build\reports\tests\testDebugUnitTest\index.html
```

### Testy integracyjne Firebase

Testy połączenia z Firebase wymagają uruchomienia lokalnego Firebase Emulator Suite oraz emulatora Android.

W pierwszym terminalu:

```powershell
firebase emulators:start --only auth,firestore --project demo-cryptobotmonitor
```

W osobnym terminalu:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=com.example.cryptobotmonitor.integration.firebase.FirebaseConnectionTest"
```

### Testy reguł bezpieczeństwa Firestore

Przy uruchomionym emulatorze Firestore wykonaj:

```powershell
cd firestore-tests
npm ci
npm test
cd ..
```

### Automatyczne testy UI

Uruchom emulator Android, a następnie wykonaj:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=com.example.cryptobotmonitor.ui.LoginScreenTest"
```

Raport testów instrumentalnych:

```powershell
start app\build\reports\androidTests\connected\debug\index.html
```

### Testowanie API w Postman

1. Otwórz Postman.
2. Wybierz opcję `Import`.
3. Zaimportuj plik `postman/CryptoBotMonitor.postman_collection.json`.
4. Wybierz kolekcję `CryptoBotMonitor API Tests`.
5. Uruchom kolekcję za pomocą Collection Runner.
6. Ustaw liczbę iteracji na 1 oraz odstęp pomiędzy zapytaniami na 10000 ms.
7. Sprawdź wyniki automatycznych testów.

Zastosowanie odstępu pomiędzy zapytaniami ogranicza ryzyko otrzymania odpowiedzi HTTP 429. Wyniki zależą od aktualnej dostępności oraz limitów CoinGecko API.

## Ograniczenia

- Dane zależą od dostępności i limitów CoinGecko API. W przypadku ograniczenia zapytań niektóre ekrany mogą wyświetlać dane z pamięci podręcznej.
- Android decyduje o rzeczywistym czasie uruchomienia zadań WorkManager. Interwał 15 minut nie gwarantuje dokładnego czasu dostarczenia powiadomienia.
- Krótkotrwałe zmiany cen występujące pomiędzy kolejnymi kontrolami mogą nie zostać wykryte.
- Dostarczenie powiadomień zależy od uprawnień, ustawień systemu oraz dostępności danych rynkowych.
- Bot wykorzystuje wcześniej zdefiniowane komendy tekstowe.
- Aplikacja ma charakter informacyjny i nie umożliwia handlu kryptowalutami.

## Autor

Danylo Smiian – projekt inżynierski, Informatyka, Uniwersytet DSW Ideis we Wrocławiu.
