# AI usage

> Fill in the parts marked **TODO** yourself after you run and review the app.
> The instructor grades honesty, especially the "AI was wrong" cases. Do not invent them: write what you really found.

## 1. Which AI tools did you use, and for what?

Claude (Anthropic) generated the first version of the whole project from the SIS1, SIS3 and SIS4 descriptions and the course syllabus: Gradle setup, data layer, ViewModels, Compose screens, navigation, unit tests, the diagrams in `/design` and the documentation.

TODO: add any other tools you used afterwards (Android Studio autocomplete, other chatbots, documentation) and what for.

## 2. Your 3 most useful prompts

1. (the real first prompt, translated) "Make the project using this syllabus and these tasks. The project idea from SIS1 was an app for booking tables online in a billiard hall or a restaurant."
2. TODO: "Сделай мне ---- напиши пронт для другого ИИ с минимальным использованием токенов"
3. TODO: copy your 3rd most useful prompt.

## 3. One case where the AI was wrong, inconsistent or ugly

TODO: after you build and run the app, write what you actually found and how you fixed it. Things worth checking in the generated code:

- The code was written without compiling it (no Android SDK was available to the AI). Do a clean build; if Gradle or the compiler complains, that is a real "AI was wrong" case: write what the error was and how you fixed it.
- Look at every screen in dark mode and with a very long venue name. Is anything ugly, clipped or hard to read?
- Is any color, font size or spacing value hardcoded in a screen file? (It should not be.)

## 4. SIS4: one place where AI put logic in the wrong layer

TODO: find a real example in your own history, or in this code. For example, if you or a tool ever moved filtering into `HomeScreen.kt`, say how you moved it back into `HomeViewModel.withFilters()`.

## 5. What did you change or write by hand?

TODO: list the files or functions you edited yourself (even small things: text, colors in `presentation/theme/Color.kt`, data in `SampleData.kt`).

## 6. Before the defense

Open every file and explain every line to yourself. The live-change part of the defense is done without AI: practise small changes such as "add more space between cards" (`Spacing` in `presentation/theme/Spacing.kt`), "add sorting by price" (`SortOrder` + `HomeViewModel.withFilters()`) and "show the number of results in the TopAppBar".
