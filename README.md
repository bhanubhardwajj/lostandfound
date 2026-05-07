# Lost & Found — SIT708 Pass Task 7.1
## Table of contents

1. [Overview](#overview)
2. [Features](#features)
3. [Tech stack](#tech-stack)
4. [Project structure](#project-structure)
5. [How the SQLite layer works](#how-the-sqlite-layer-works)
6. [Build & run](#build--run)
7. [Screens](#screens)
8. [Subtask coverage](#subtask-coverage)
9. [Known limitations](#known-limitations)

---

## Overview

The app revolves around a single SQLite table called `items` that holds every
advert. From the home screen the user can either create a new advert or open
the list of existing ones. Tapping an advert in the list opens a detail screen
with a `REMOVE` button that deletes it from the database (and tidies up its
image file from disk).

The UI follows the wireframes in the task brief — two top-level buttons, a
form for creating an advert, a list of all adverts, and a detail screen.

## Features

- **Create lost / found adverts** with a `Lost` / `Found` radio toggle, name,
  phone, description, date, location and category.
- **Image upload (mandatory)** — every advert must have a photo. Pictures are
  copied into the app's internal storage so they survive even if the user
  clears the original from their gallery.
- **Date/time stamp** — every advert is automatically stamped with the time
  it was posted. The list and detail screens render a relative `"x minutes ago"`
  / `"yesterday"` time using `android.text.format.DateUtils` so it stays
  meaningful at a glance.
- **Search & filter** — the list screen has a free-text search box (matches
  against name & description) and a category Spinner so the user can narrow
  the list down to e.g. only Electronics or only Pets.
- **Remove adverts** — the detail screen has a `REMOVE` button protected by
  a quick confirmation dialog. The image file is deleted from disk too.

## Tech stack

| Thing | What I used |
| --- | --- |
| Language | Java |
| Min SDK | 24 (Android 7.0) |
| Target SDK | 34 |
| Persistence | SQLite via `SQLiteOpenHelper` |
| List | `RecyclerView` + `CardView` |
| Image picking | `ActivityResultContracts.GetContent` |
| Theme | `Theme.AppCompat.Light.NoActionBar` with custom Material colours |

## Project structure

```
app/src/main/
├── AndroidManifest.xml
├── java/com/deakin/lostandfound/
│   ├── MainActivity.java          # Home — two big buttons
│   ├── CreateAdvertActivity.java  # Form to create a new advert
│   ├── ListItemsActivity.java     # List + search + filter
│   ├── ItemDetailActivity.java    # Detail + REMOVE
│   ├── ItemAdapter.java           # RecyclerView adapter
│   ├── DatabaseHelper.java        # SQLite wrapper
│   └── Item.java                  # POJO
└── res/
    ├── layout/                    # Activity & list-item layouts
    ├── values/                    # strings, colors, themes
    └── drawable/                  # placeholder + launcher icons
```

## How the SQLite layer works

`DatabaseHelper` extends `SQLiteOpenHelper`. The schema is one flat `items`
table with the columns described in the code, and the database version was
bumped to `2` when I added the `category`, `image_path` and `timestamp`
columns for the subtask requirements. Useful methods:

- `insertItem(Item)` — writes a new advert and returns its row id
- `getAllItems(category, search)` — returns all adverts, optionally filtered
  by category and a free-text search, ordered newest-first by `timestamp`
- `getItem(id)` — fetches a single advert (used by the detail screen)
- `deleteItem(id)` — drops an advert by id

## Build & run

1. Open the project folder in **Android Studio Hedgehog or newer**.
2. Let Gradle sync. The first sync downloads dependencies and may take a few
   minutes on a slow connection.
3. Plug in a device with USB debugging on, or fire up an AVD running API 24+.
4. Hit the green **Run** button.

No special permissions to accept at runtime — the image picker uses
`ACTION_GET_CONTENT` so the system handles permission grants implicitly.

## Screens

1. **Home** — `Create a new advert` and `Show all lost & found items` buttons.
2. **Create advert** — Lost/Found radio, name, phone, description, category
   spinner, date (date picker), location, image picker, Save.
3. **List** — Search box, category filter spinner, scrollable list of cards
   (thumbnail + title + relative time + location + category badge).
4. **Detail** — Full image, all fields, big red `REMOVE` button.

## Subtask coverage

| Requirement | Where it lives |
| --- | --- |
| Search/filter by category | `ListItemsActivity` + `DatabaseHelper.getAllItems()` |
| Mandatory image upload | `CreateAdvertActivity.attemptSave()` validation block |
| Date/time stamp | `Item.timestamp` + `System.currentTimeMillis()` on save, rendered with `DateUtils.getRelativeTimeSpanString` |

## Known limitations

- The image is stored on disk; if the user uninstalls the app the photo goes
  with it. A future version could push images (and the database) to a remote
  server so adverts are visible across devices.
- There's no user accounts — anyone using the device can delete any advert.
  This is fine for a single-device assignment but would obviously be wrong in
  the real world.
- Search is a simple `LIKE` query, not a proper full-text index. For the
  current data volumes that's plenty quick.
