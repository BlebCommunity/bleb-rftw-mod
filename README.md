# Bleb RFTW

The mod responsible for running the game in the modded Bleb RFTW map.

## Development

Clone this repo, and open it in the IDE of your choice. The usual recommendation for an IDE is either IntelliJ IDEA or Eclipse.

If at any point you are missing libraries in your IDE, or you've run into problems you can run `gradlew --refresh-dependencies` to refresh the local cache.
Run `gradlew clean` to reset everything {this does not affect your code} and then start the process again.

You can use the `runClient` gradle task to spin up a local client for testing, or `runServer` to spin up a server.
Any game files from doing this will be generated in the `run` folder for a persistent instance between runs, and will be ignored by git.

### Mapping Names:

By default, the MDK is configured to use the official mapping names from Mojang for methods and fields in the Minecraft codebase.
These names are covered by a specific license.
All modders should be aware of this license.
For the latest license text, refer to the mapping file itself, or the reference copy here: https://github.com/NeoForged/NeoForm/blob/main/Mojang.md

### Additional Resources:

- Community Documentation: https://docs.neoforged.net/
- NeoForged Discord: https://discord.neoforged.net/

## Contributing

- **Never** push directly to `main`, instead create a branch from `main` for new code, ideally beginning with `<your-name>/` (or an abbreviation/nickname) to avoid conflicting branch names.
- When you push your branch, you can create a Pull Request (PR) for it.
  Make sure the name of the PR is descriptive and useful.
  A CI workflow will run your code and ensure it builds, saving an artifact on the workflow with the result.
- If the PR is successfully building, it is recommended to ask someone else to review your PR.
- Once your PR is done you can Squash and Merge it into `main`.
  Keep the generated title for the squashed commit containing the name and number of the PR.
  After the merge, GitHub should automatically delete your feature branch for you to keep the open branches tidy.

This will help us keep a clean `main` branch with consistent commit names tied to the larger PRs, and avoid commits that don't build or are untidy.

## AI Use Policy
The creation of Bleb RFTW will be 100% person-led and person contributed, where generative AI (LLMs, autonomous coding agents, etc.) is NOT writing our code. Do not use AI agents to develop code for our project, we won't accept it and we will immediately remove you from the project. There is a very narrow exception where you may engage in local review and troubleshooting (i.e. read only), asking isolated questions where you are the one processing feedback, manually rewriting, auditing, and submitting your code for review by our coding team and approval by our core code admin team.

Very simply, do not use AI to write your code.
