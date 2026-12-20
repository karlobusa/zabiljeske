# Zabilješke

Android aplikacija za seminarski zadatak 3 iz kolegija Mobilne tehnologije. Služi za izradu i upravljanje osobnim bilješkama spremljenima u lokalnoj SQLite bazi. Projekt je pisan u Javi i XML-u te se temelji na konceptima RecyclerViewa iz prethodnog zadatka i nastavnom primjeru AsyncRoom.

## Zahtjevi zadatka

Prema uputama kolegija za Zadatak Room, aplikacija mora omogućiti:

- Prikaz svih spremljenih bilježaka u RecyclerViewu pri pokretanju.
- Otvaranje novog Activityja za unos pomoću FloatingActionButtona u donjem desnom kutu.
- Spremanje bilježaka u SQLite pomoću biblioteke Room te prikaz nove bilješke nakon povratka na popis.
- Otvaranje odabrane bilješke klikom na red, izmjenu podataka gumbom **Save** i brisanje gumbom **Delete** uz potvrdu u dijalogu.
- Povratak na popis s osvježenim podacima nakon spremanja ili brisanja.

Bilješka u ovom rješenju ima automatski generirani ID, naslov i sadržaj.

## Tehnologije

| Tehnologija | Uloga |
|---|---|
| Java i XML | Logika aplikacije i korisničko sučelje |
| Room 2.5.2 / SQLite | Trajna lokalna pohrana i pristup podacima |
| RecyclerView 1.3.2 | Prikaz i recikliranje redova |
| Material Components 1.9.0 | FloatingActionButton |
| ExecutorService | Izvršavanje operacija nad bazom na radnoj niti |

Projekt koristi Gradle 7.5, Android Gradle Plugin 7.4.2, compile SDK 33, target SDK 33, minimalni API 29 i izvorni kod kompatibilan s Javom 8.

## Struktura koda

Glavni paket je `hr.oss.zabiljeske`.

| Datoteka | Odgovornost |
|---|---|
| [Note.java](app/src/main/java/hr/oss/zabiljeske/Note.java) | Room Entity. Definira tablicu `notes` s primarnim ključem i sadržajem bilješke. |
| [NoteDao.java](app/src/main/java/hr/oss/zabiljeske/NoteDao.java) | DAO s upitima za dohvat i metodama za unos, izmjenu i brisanje. |
| [AppDatabase.java](app/src/main/java/hr/oss/zabiljeske/AppDatabase.java) | Jedna zajednička instanca Room baze `notes.db` i executor s jednom radnom niti za operacije nad bazom. |
| [MainActivity.java](app/src/main/java/hr/oss/zabiljeske/MainActivity.java) | Popis bilježaka, otvaranje uređivača i ponovno učitavanje podataka u `onResume()`. |
| [NoteAdapter.java](app/src/main/java/hr/oss/zabiljeske/NoteAdapter.java) | Adapter i ViewHolder koji listu objekata Note povezuju s kontrolama reda. |
| [NoteActivity.java](app/src/main/java/hr/oss/zabiljeske/NoteActivity.java) | Unos i uređivanje bilješke, spremanje i brisanje uz dijalog. |

Tri XML datoteke definiraju [glavni zaslon](app/src/main/res/layout/activity_main.xml), [jedan red liste](app/src/main/res/layout/note_row.xml) i [zaslon za unos i uređivanje](app/src/main/res/layout/activity_note.xml).

## Kako podaci prolaze kroz aplikaciju

```mermaid
flowchart TD
    A["MainActivity: onResume()"] --> B["ExecutorService: radna nit"]
    B --> C["NoteDao.getAll()"]
    C --> D["Room / SQLite: notes.db"]
    D --> E["List&lt;Note&gt;"]
    E --> F["runOnUiThread()"]
    F --> G["NoteAdapter.showNotes()"]
    G --> H["RecyclerView"]
    H --> I["Klik na red: Intent s ID-em"]
    A --> J["FAB: Intent za unos"]
    I --> K["NoteActivity"]
    J --> K
    K --> L["ExecutorService: insert / update / delete"]
    L --> D
    L --> M["runOnUiThread(): finish()"]
    M --> A
```

Pri otvaranju aplikacije `MainActivity.onResume()` predaje dohvat bilježaka executor-u. DAO izvrši upit nad bazom, a dobiveni popis predaje se adapteru na glavnoj niti. RecyclerView tada prikazuje potrebne redove.

Kod dodavanja nove bilješke uređivač se otvara s ID-em 0, koji Room tumači kao zahtjev za automatskim generiranjem identiteta pri unosu. Klik na postojeći red prosljeđuje ID preko Intenta kako bi uređivač iz baze učitao upravo tu bilješku. Nakon uspješnog spremanja ili brisanja uređivač poziva `finish()`, a glavni Activity pri povratku ponovno učitava bilješke iz baze.

## Pokretanje

1. Klonirati ovaj repozitorij.
2. U Android Studiju otvoriti njegovu korijensku mapu koja sadrži `settings.gradle`.
3. Postaviti Gradle JDK na JDK 17 i provjeriti da je instaliran Android SDK API 33.
4. Izvršiti Gradle Sync uz pristup internetu radi preuzimanja ovisnosti.
5. Odabrati konfiguraciju `app` i emulator ili uređaj s API-jem 29 ili novijim, pa kliknuti Run.

Za izgradnju iz terminala, nakon konfiguriranja SDK-a i JDK-a:

Linux i macOS:

```bash
./gradlew :app:assembleDebug
```

Windows (PowerShell):

```powershell
.\gradlew.bat :app:assembleDebug
```

Android Studio na svakom računalu koristi vlastitu lokaciju Android SDK-a. Datoteka local.properties izuzeta je iz Git repozitorija. Pri prvom otvaranju treba potvrditi lokalni SDK i Gradle JDK. Ako je repozitorij privatan, osoba koja klonira ili povlači kod treba dobiti pristup na GitHubu.

## Teme za zajednički prolazak koda

Cilj mi je razumjeti svaki važan dio rješenja i moći ga samostalno objasniti na seminarskoj obrani. Posebno mi je korisno proći sljedeće:

1. **Room i SQLite** – kako anotacije Entity, PrimaryKey i Dao definiraju model i pristup bazi, kako Room generira implementaciju DAO-a i zašto koristimo singleton.
2. **Activity i životni ciklus** – zašto povezujemo kontrole u onCreate(), a popis učitavamo u onResume(). Kako Intent prenosi ID bilješke i što se događa pri finish().
3. **RecyclerView** – uloge Adaptera, ViewHoldera i LayoutManagera te kada se pozivaju onCreateViewHolder(), onBindViewHolder() i getItemCount().
4. **Procesi i niti** – zašto čitanje ili pisanje baze prepuštamo ExecutorServiceu, kako runOnUiThread() vraća obradu na glavnu nit te kako dolazi do blokiranja sučelja i ANR-a.
5. **Servisi** – razlika između Android Servicea i radne niti te namjena started i bound servisa. Servisi su zasebna teorijska tema druge provjere prema obavijesti kolegija.
6. **Pregled izvedbe** – ispravnost spremanja i osvježavanja, ponašanje pri rotaciji zaslona ili povratku iz uređivača, obrada grešaka i prijedlozi za jednostavniji, razumljiv kod.

## Trenutačno stanje i provjera

Izvorni kod obuhvaća sve funkcionalnosti propisane zadatkom. Izvorna verzija izgrađena je i pokrenuta na emulatoru. Za pojednostavljenu verziju provjereni su Java kompilacija, pretvorba u DEX i SQL operacije koje je Room generirao. Završnu Gradle izgradnju i funkcionalne scenarije na uređaju treba potvrditi za ovu verziju.

Plan funkcionalne provjere:

- Dodati dvije različite bilješke i provjeriti popis.
- Otvoriti jednu bilješku, izmijeniti je i spremiti. Provjeriti da se ažurira postojeći red.
- Odustati od brisanja pa ga ponovno pokrenuti i potvrditi.
- Zatvoriti aplikaciju, ponovno je pokrenuti i provjeriti trajnost pohrane.
- U Database Inspectoru pregledati tablicu `notes` i vrijednosti primarnih ključeva.

Povratne informacije o ispravnosti, kvaliteti i razumljivosti implementacije su dobrodošle.
