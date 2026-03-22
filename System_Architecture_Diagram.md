# System Architecture Diagram for 8-Puzzle Game

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                           │
├─────────────────────────────────────────────────────────────────┤
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  │
│  │   Main Window   │  │   Game Grid     │  │  Control Panel  │  │
│  │   (JFrame)      │  │   (3x3 Grid)    │  │   (Buttons)     │  │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘  │
│           │                     │                     │          │
│           └─────────────────────┼─────────────────────┘          │
│                                 │                                │
└─────────────────────────────────┼────────────────────────────────┘
                                  │
┌─────────────────────────────────┼────────────────────────────────┐
│                    BUSINESS LOGIC LAYER                         │
├─────────────────────────────────┼────────────────────────────────┤
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  │
│  │  Game Manager   │  │  Move Validator │  │  State Manager  │  │
│  │                 │  │                 │  │                 │  │
│  │ • Game Rules    │  │ • Move Logic    │  │ • Board State   │  │
│  │ • Win Detection │  │ • Tile Movement │  │ • Theme State   │  │
│  │ • Game Flow     │  │ • Validation    │  │ • Move History  │  │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘  │
│           │                     │                     │          │
│           └─────────────────────┼─────────────────────┘          │
│                                 │                                │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  │
│  │  Algorithm      │  │  Theme Manager  │  │  Event Handler  │  │
│  │  Engine         │  │                 │  │                 │  │
│  │                 │  │ • Light Theme   │  │ • Button Events │  │
│  │ • Solvability   │  │ • Dark Theme    │  │ • Tile Events   │  │
│  │ • Hint System   │  │ • Color Schemes │  │ • Timer Events  │  │
│  │ • Shuffle Logic │  │ • UI Updates    │  │ • Action Events │  │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘  │
└─────────────────────────────────┼────────────────────────────────┘
                                  │
┌─────────────────────────────────┼────────────────────────────────┐
│                      DATA LAYER                                 │
├─────────────────────────────────┼────────────────────────────────┤
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  │
│  │  Game Board     │  │  Move History   │  │  Configuration  │  │
│  │  (2D Array)     │  │  (Stack)        │  │  Data           │  │
│  │                 │  │                 │  │                 │  │
│  │ • Board State   │  │ • Undo Stack    │  │ • Theme Config  │  │
│  │ • Tile Values   │  │ • Move Count    │  │ • Game Settings │  │
│  │ • Blank Position│  │ • State History │  │ • UI Properties │  │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

## Detailed Component Description

### 1. PRESENTATION LAYER

#### Main Window (JFrame)
- **Purpose**: Primary application window
- **Components**: 
  - Title bar with "8-Puzzle Game"
  - Window controls (minimize, maximize, close)
  - BorderLayout for component organization

#### Game Grid (3x3 Grid)
- **Purpose**: Visual representation of puzzle tiles
- **Components**:
  - 9 JButton objects arranged in GridLayout
  - Individual tile styling and theming
  - Click event handling for tile movement

#### Control Panel
- **Purpose**: User interaction controls
- **Components**:
  - Shuffle Button: Generate new puzzle
  - Theme Button: Switch between light/dark themes
  - Hint Button: Show optimal move suggestion
  - Undo Button: Revert last move
  - Move Counter: Display current move count

### 2. BUSINESS LOGIC LAYER

#### Game Manager
- **Responsibilities**:
  - Initialize game state
  - Manage game flow and rules
  - Detect win conditions
  - Coordinate between components

#### Move Validator
- **Responsibilities**:
  - Validate tile movement legality
  - Ensure moves are adjacent to blank space
  - Update board state after valid moves
  - Track blank tile position

#### State Manager
- **Responsibilities**:
  - Maintain current board configuration
  - Manage theme state (light/dark)
  - Track move history
  - Handle state transitions

#### Algorithm Engine
- **Responsibilities**:
  - Implement solvability checking algorithm
  - Generate intelligent hints using Manhattan distance
  - Create random but solvable puzzle configurations
  - Optimize puzzle generation

#### Theme Manager
- **Responsibilities**:
  - Manage color schemes for light and dark themes
  - Update UI components with theme changes
  - Maintain consistent visual appearance
  - Handle theme switching logic

#### Event Handler
- **Responsibilities**:
  - Process user interactions
  - Handle button click events
  - Manage tile click events
  - Coordinate timer events for animations

### 3. DATA LAYER

#### Game Board (2D Array)
- **Structure**: `int[][] board = new int[3][3]`
- **Purpose**: Store current puzzle state
- **Values**: 1-8 for tiles, 0 for blank space

#### Move History (Stack)
- **Structure**: `Stack<int[][]> undoStack`
- **Purpose**: Store previous board states for undo functionality
- **Operations**: Push (save state), Pop (restore state)

#### Configuration Data
- **Purpose**: Store application settings and properties
- **Components**:
  - Theme configuration
  - Game settings
  - UI properties

## Data Flow Diagram

```
User Input → Event Handler → Business Logic → Data Layer
     ↑                                           ↓
     └────────── UI Updates ←────────────────────┘
```

## Component Interaction

1. **User clicks a tile**:
   - Event Handler receives click event
   - Move Validator checks if move is legal
   - State Manager updates board state
   - Data Layer stores new state
   - UI updates to reflect changes

2. **User clicks Shuffle**:
   - Algorithm Engine generates new puzzle
   - Solvability algorithm ensures puzzle is solvable
   - State Manager resets game state
   - UI refreshes with new puzzle

3. **User clicks Theme**:
   - Theme Manager switches theme
   - State Manager updates theme state
   - UI components update colors
   - Visual appearance changes

4. **User clicks Hint**:
   - Algorithm Engine calculates optimal move
   - Hint system highlights suggested tile
   - Timer event removes highlight after delay
   - UI shows temporary visual feedback

5. **User clicks Undo**:
   - Data Layer pops previous state from stack
   - State Manager restores board configuration
   - Move counter decrements
   - UI updates to show previous state

## System Properties

### Scalability
- Modular design allows easy extension
- Algorithm engine can support larger grids
- Theme system can accommodate new themes

### Maintainability
- Clear separation of concerns
- Well-defined interfaces between layers
- Consistent coding patterns

### Performance
- Efficient data structures (2D array, Stack)
- Optimized algorithms for 3x3 grid
- Minimal memory footprint

### Extensibility
- Easy to add new features
- Plugin architecture for themes
- Configurable game parameters 