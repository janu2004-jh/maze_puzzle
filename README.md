# maze_puzzle
MAAZE EXPLORER : 
Overview
The game is a GUI-based maze explorer built in Java using Swing and AWT. The main class is MazeExplorer, which extends JFrame and handles key logic, window setup, and events. Players navigate a randomly generated maze, collect stars, avoid fog-of-war regions, and aim to reach the exit before time runs out.

Core Features
Maze Generation: The maze uses a depth-first search to create a unique layout of walls for every new game.

Fog-of-War: Fog obscures cells not in close proximity (radius 2) to the player, increasing challenge and replayability.

Collectibles: Nine stars are randomly placed for the player to collect, each awarding points. The exit is another unique cell, which the player must reach to win.

Timer System: Players have exactly 120 seconds (2 minutes) to complete the maze. The countdown is displayed at the top.

Score System: Each collected star gives 10 points. Escaping the maze displays the final score and resets the game.

GUI Features
Central Maze Panel: The maze displays dynamic fog, colored cells, player and exit markers, stars, and wall boundaries using custom painting.

Info Bar: Located at the top; displays controls, current score, and time remaining, all with styled fonts and colors.

Responsive Controls: Uses arrow keys (or WASD) for movement. Listens for key events and acts accordingly.

Game Logic
The maze is recreated upon each game start using startNewGame() and generateMaze() methods.

The player and exit positions are always at opposite corners.

Collecting all stars and reaching the exit is the win objective; running out of time resets the maze and restarts.

All collision and movement logic is handled in canMove() and movePlayer() methods, with feedback via pop-up dialogs on win or timeout.

Structure
MazeExplorer: Main class, handles app logic, user interaction, scoring, and timer.

MazePanel: Handles custom drawing of the maze, fog logic, player, exit, and star rendering.

MazeCell: Internal static class, models the maze cell with wall states and visitation flags.

