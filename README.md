# System rezerwacji sal

Aplikacja backendowa umożliwiająca tworzenie, przeglądanie oraz anulowanie rezerwacji sal spotkań. Projekt został przygotowany w ramach zadania rekrutacyjnego na stanowisko Junior Java Developer.

## Technologie

- Java 17
- Spring Boot 4.2.1
- Spring Data JPA
- Hibernate
- H2 Database
- Maven
- Lombok
- JUnit 6
- AssertJ
- MockMvc
- Swagger / OpenAPI

## Uruchomienie aplikacji

Do uruchomienia projektu wymagane jest JDK 17. Projekt zawiera Maven Wrapper.

Po pobraniu projektu należy przejść do katalogu zawierającego plik `pom.xml`.

### Windows

```bash
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
./mvnw spring-boot:run
```

Po uruchomieniu aplikacja dostępna jest pod adresem:

http://localhost:8080

Dokumentacja Swagger UI:

http://localhost:8080/swagger-ui/index.html

Aplikacja korzysta z bazy H2 w trybie plikowym. Dane przechowywane są w katalogu `data` i pozostają dostępne po ponownym uruchomieniu aplikacji.

Nie jest wymagana instalacja zewnętrznej bazy danych ani Dockera.

## Struktura projektu

Projekt został podzielony na dwa główne pakiety:

- `domain.reservations` – logika biznesowa, encja, repozytorium, mapper, wyjątki oraz DTO.
- `infrastructure` – kontroler REST, obsługa wyjątków oraz obiekty odpowiedzi API.

Klasa `ReservationFacade` stanowi punkt dostępu do operacji związanych z rezerwacjami. Poszczególne odpowiedzialności zostały rozdzielone pomiędzy klasy `ReservationAdder`, `ReservationRetriever` oraz `ReservationCancel`.

## Reguły biznesowe

- Data zakończenia rezerwacji musi być późniejsza niż data rozpoczęcia.
- Aktywne rezerwacje tej samej sali nie mogą nakładać się czasowo.
- Różne sale mogą być zarezerwowane w tym samym czasie.
- Rezerwacja może rozpocząć się w momencie zakończenia poprzedniej.
- Anulowana rezerwacja nie blokuje ponownego zajęcia terminu.
- Anulować można wyłącznie aktywną rezerwację.

## REST API

| Metoda | Endpoint | Opis |
|--------|----------|------|
| POST | `/api/v1/reservations` | Utworzenie rezerwacji |
| GET | `/api/v1/reservations` | Pobranie listy rezerwacji |
| GET | `/api/v1/reservations/{id}` | Pobranie rezerwacji po ID |
| PATCH | `/api/v1/reservations/{id}/cancel` | Anulowanie rezerwacji |

### Utworzenie rezerwacji

```http
POST /api/v1/reservations
Content-Type: application/json
```

```json
{
  "roomName": "Room A",
  "personMakingTheReservation": "Jan Testowy",
  "startReservationDate": "2030-11-10T10:00:00",
  "endReservationDate": "2030-11-10T12:00:00"
}
```

Przykładowa odpowiedź `201 Created`:

```json
{
  "reservationId": 1,
  "roomName": "Room A",
  "personMakingTheReservation": "Jan Testowy",
  "startReservationDate": "2030-11-10T10:00:00",
  "endReservationDate": "2030-11-10T12:00:00",
  "reservationStatus": "ACTIVE",
  "cancelledBy": null,
  "createAt": "2026-12-29T10:00:00Z"
}
```

### Pobranie rezerwacji po ID

```http
GET /api/v1/reservations/1
```

Odpowiedź `200 OK` zawiera obiekt rezerwacji o wskazanym identyfikatorze.

### Pobranie listy rezerwacji

```http
GET /api/v1/reservations?page=0&size=10
```

Lista obsługuje paginację, sortowanie oraz opcjonalne filtrowanie po nazwie sali.

| Parametr | Wartość domyślna | Opis |
|----------|------------------|------|
| roomName | brak | Nazwa sali |
| page | 0 | Numer strony |
| size | 20 | Liczba elementów na stronie, maksymalnie 20 |
| sortField | START_RESERVATION_DATE | Pole sortowania |
| direction | ASC | Kierunek sortowania ASC lub DESC |

Przykład filtrowania:

```http
GET /api/v1/reservations?roomName=Room%20A&page=0&size=10&direction=DESC
```

Przykładowa odpowiedź dla pustej listy `200 OK`:

```json
{
  "content": [],
  "totalElements": 0,
  "totalPages": 0,
  "page": 0,
  "size": 10
}
```

### Anulowanie rezerwacji

```http
PATCH /api/v1/reservations/1/cancel
Content-Type: application/json
```

```json
{
  "cancelledBy": "Jan Testowy"
}
```

Przykładowa odpowiedź `200 OK`:

```json
{
  "reservationId": 1,
  "roomName": "Room A",
  "personMakingTheReservation": "Jan Testowy",
  "startReservationDate": "2030-11-10T10:00:00",
  "endReservationDate": "2030-11-10T12:00:00",
  "reservationStatus": "CANCELLED",
  "cancelledBy": "Jan Testowy",
  "createAt": "2026-12-29T10:00:00Z"
}
```

## Obsługa błędów

Obsługa wyjątków biznesowych oraz błędów walidacji DTO została zrealizowana za pomocą `@RestControllerAdvice`.

| Kod HTTP | Przyczyna |
|----------|-----------|
| 400 Bad Request | Niepoprawne dane wejściowe lub zakres dat |
| 404 Not Found | Nie znaleziono rezerwacji |
| 409 Conflict | Konflikt terminów lub próba ponownego anulowania rezerwacji |

Przykładowa odpowiedź dla konfliktu terminów:

```json
{
  "status": 409,
  "message": "This date is busy",
  "timestamp": "2026-12-29T10:05:00Z"
}
```

## Testy

Uruchomienie wszystkich testów:

### Windows

```bash
.\mvnw.cmd test
```

### Linux / macOS

```bash
./mvnw test
```

W projekcie znajdują się testy jednostkowe oraz integracyjne.

Testy jednostkowe wykorzystują własną implementację repozytorium in-memory, dzięki czemu logika biznesowa może być sprawdzana bez uruchamiania kontekstu Springa.

Testy integracyjne wykorzystują Spring Boot, MockMvc oraz osobną bazę H2 działającą w pamięci.

Testowane scenariusze obejmują między innymi:

- tworzenie rezerwacji,
- walidację przedziałów czasowych,
- różne warianty nakładania się rezerwacji,
- rezerwowanie różnych sal w tym samym czasie,
- anulowanie i ponowne rezerwowanie terminu,
- filtrowanie oraz paginację,
- obsługę błędów HTTP.

## Decyzje projektowe

Zdecydowałem się na zastosowanie fasady, aby oddzielić kontroler od szczegółów logiki biznesowej. Podział odpowiedzialności na mniejsze klasy ułatwia rozwijanie poszczególnych operacji oraz ich testowanie.

Do przechowywania danych wybrałem H2 w trybie plikowym ze względu na prostotę uruchomienia projektu i możliwość zachowania danych pomiędzy restartami aplikacji.

Najwięcej uwagi poświęciłem wykrywaniu konfliktów czasowych, szczególnie przypadkom granicznym, w których jedna rezerwacja kończy się dokładnie w momencie rozpoczęcia kolejnej. Do weryfikacji tych przypadków wykorzystałem testy parametryzowane.

Przy większej ilości czasu rozbudowałbym zabezpieczenie przed równoczesnym utworzeniem dwóch rezerwacji tej samej sali, dodał migracje bazy danych oraz rozszerzył zakres testów integracyjnych.

## Wykorzystanie AI

Ze względu na ograniczony czas korzystałem z narzędzi generatywnej AI jako wsparcie przy weryfikacji rozwiązania oraz dokumentacji.