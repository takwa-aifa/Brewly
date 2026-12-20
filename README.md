# Brewly

Brewly is a native Android app for ordering from a coffee shop. Customers choose and customise a drink, order it, and follow it live until it is ready. Baristas see the orders arrive and move them forward.

Third-year Software Engineering project by Takwa Aifa.

![Home, menu, product, cart, order tracking and staff orders](docs/screenshots.jpg)

## Features

**Customers**

- Create an account, log in, reset the password
- Browse the menu by category, search it, and save favourites
- Choose a size, extras and a quantity, with a live price
- Keep a cart that is saved in the cloud
- Order with a note for the barista, then pay at the counter
- Follow each order live, and cancel it until the barista starts
- See past orders and edit the profile

**Staff**

- See all unfinished orders, oldest first, updated live
- Move an order to its next step, or cancel it before it is started
- Get a warning when the price of an order does not match the menu

## Technology

| Part | Choice |
| --- | --- |
| Language | Java 11 |
| Interface | XML layouts, Material 3, ViewBinding |
| Architecture | MVVM with repositories, LiveData |
| Navigation | Navigation component, 2 activities with fragments |
| Accounts | Firebase Authentication (email and password) |
| Database | Cloud Firestore |
| Images | Glide, with photos bundled in the app |
| Android versions | 7.0 (API 24) and newer |

## Architecture

```
Fragment  ->  ViewModel  ->  Repository  ->  Firebase
(shows)       (decides)      (reads, writes)
```

- Only the classes in `data/repository` use Firebase.
- Each screen observes its ViewModel, which shows loading, success or error.
- `AppContainer` creates the repositories once and shares them.
- The rules for prices, filters and forms are plain Java classes in `util`, so they are easy to test.

```
app/src/main/java/com/brewly/app/
  data/model/        the Firestore documents as Java classes
  data/repository/   all Firebase code
  ui/                one package for each feature
  util/              prices, dates, validation, search
```

## Database

| Path | Content |
| --- | --- |
| `users/{uid}` | Name, email, phone and role (`customer` or `staff`) |
| `users/{uid}/cart/{id}` | The cart, one document for each choice of product, size and extras |
| `users/{uid}/favorites/{productId}` | Favourite products |
| `categories/{id}` | The categories of the menu |
| `products/{id}` | The menu, with sizes, extras and prices |
| `orders/{id}` | The orders, with a copy of the items and prices |

Prices are whole numbers of millimes: `6500` means 6.500 TND. This avoids rounding errors.

The status of an order goes `PENDING` > `PREPARING` > `READY` > `COMPLETED`. An order can become `CANCELLED` only while it is `PENDING`.

Checkout is one Firestore transaction. It reads the current prices, creates the order and empties the cart. Either everything is saved or nothing is.

## Security

The rules in [`firestore.rules`](firestore.rules) run on Google's servers, so a modified app cannot avoid them.

- A new account is always a customer, and the app can never change a role.
- Customers read only their own profile, cart, favourites and orders.
- Customers can only cancel their own order, and only while it is pending.
- Staff can change only the status of an order, one step at a time.
- Nobody can delete an order or a profile.

### Known limitation: the total is calculated on the phone

Firestore rules cannot go through a list of items and add up their prices. They check only that the total is a whole number above zero. Somebody with a modified app could therefore send a false total.

What limits the risk:

- The app calculates the total again from the current menu at checkout.
- The staff screen compares each order with the menu and shows "Check price" when they differ.
- No money moves online, because customers pay at the counter.

A real business would calculate the total on a server, for example with Cloud Functions. That needs a paid Firebase plan.

## Run the project

You need Android Studio Rabbit 1 (2026.2.1) or newer, and API 37 installed in the SDK Manager.

1. Open the project in Android Studio.
2. Put `google-services.json` in the `app` folder. It is not in Git. Use the file that comes with the submission, or make your own:
   1. Create a Firebase project and add an Android app named `com.brewly.app`.
   2. Turn on **Email/Password** in Authentication.
   3. Create a Firestore database and publish `firestore.rules`.
   4. Create the two indexes listed in `firestore.indexes.json`.
3. Run the app and create an account.

**Staff account:** create a normal account, then change its `role` to `staff` in the Firebase console. Staff orders then appears in its profile.

**New database:** the menu is empty at first. Log in as staff, open **Menu**, and use the button that adds the starter menu.

## Tests

| Tests | What they check | Result |
| --- | --- | --- |
| 41 unit tests | Prices, cart, search, forms, order steps | All pass |
| 13 security tests | A real customer account tries to break the rules | All pass |
| 4 device tests | Form errors, rotation, app package | All pass |
| Android lint | Common mistakes | No errors |

Last run on 20 December 2026. The app was used on Android 8.1 (emulator) and Android 17 (Samsung phone). Android 7.0 is the minimum, but it has not been tested.

```
.\gradlew.bat testDebugUnitTest lintDebug
.\gradlew.bat connectedDebugAndroidTest
```

The second command needs a device and an internet connection. It creates a temporary account and a few cancelled orders in the database.

## Possible next steps

- Calculate totals on a server
- Send a notification when an order is ready
- Let staff edit the menu in the app
- Pay online

## Credits

- Photos: Pexels. See [`licenses/Photos-Pexels.txt`](licenses/Photos-Pexels.txt).
- Fonts: Playfair Display and DM Sans, SIL Open Font License. See the `licenses` folder.
- Icons: Material Design icons by Google, Apache License 2.0.
