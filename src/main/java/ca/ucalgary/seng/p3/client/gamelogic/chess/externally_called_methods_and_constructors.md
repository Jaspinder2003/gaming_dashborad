## Methods

### In Player:
- **processInput()**:  
  Receives ChessCommand from client as argument and returns ChessCommand 
  that will be sent back as response to client.  

**Note**: The above method is called on the ClientHandler field 
referencing the Player object associated with the client connection.

### In PlayerPair:
- **getRandomPlayer()**:  
  Randomly returns one of the two players and marks the other player as "otherPlayer".
* **getOtherPlayer()**:  
    Returns the player that wasn't returned by getRandomPlayer().

**Note**: The above two methods would be called on the "players" field of an instance of ChessGame

---

## Constructors

### In ChessGame:
- **ChessGame()**:  
  Creates a chess game with two opponent players and initializes the board.
  
**Note**: The client will have a class that contains the information for the
initial layout of pieces on the board, so all the server needs to send to the
client when a game starts is a StartChessGame command which includes a boolean
field that tells the client which perspective the board needs to be presented 
from (i.e. white or black). 