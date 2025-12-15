import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList; //for snake's body growth
import java.util.Random; //for position food at random places
import javax.swing.*; 

public class SnakeGame extends JPanel implements ActionListener, KeyListener{
    private class Tile{
            int x;
            int y;
            Tile (int x, int y){
                this.x = x;
                this.y =y;
            }
        };

    int boardWidth;
    int boardHeight;
    int tileSize  =25;
    
    //snake
    Tile snakeHead;
    ArrayList<Tile> snakeBody;

    //food
    Tile food;

    Random random;

    //game logic(creating a variable for the timer)
    Timer gameLoop;
    int velocityX;
    int velocityY;
    boolean gameOver = false;
        
    //constructor
    SnakeGame(int boardWidth, int boardHeight) {
        this.boardWidth = boardWidth;
        this.boardHeight = boardHeight;
        setPreferredSize(new Dimension(this.boardWidth, this.boardHeight));
        setBackground(Color.blue);
        addKeyListener(this);
        setFocusable(true);

        //position of snakehead
        snakeHead = new Tile(5,5);
        snakeBody = new ArrayList<Tile>();

        //position of food
        food = new Tile(10,10);

        //random object
        random = new Random();

        //function
        placeFood();

        velocityX = 0;
        velocityY = 1;

        //telling the timer what to do every 100ms
        gameLoop  = new Timer(150, this);
        gameLoop.start();
        
    }

    // graphics g is used to draw
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }

    //function to draw the snake
    public void draw(Graphics g) {
        //grid
        // for (int i = 0; i< boardWidth/tileSize; i++){
        //     g.drawLine(i*tileSize,0, i*tileSize, boardHeight);
        //     g.drawLine(0, i*tileSize, boardWidth, i*tileSize );
        // } 

        //food
        g.setColor(Color.white);
       // g.fillRect(food.x * tileSize, food.y * tileSize, tileSize, tileSize );
        g.fillOval(food.x*tileSize, food.y*tileSize, tileSize, tileSize);

        //snake Head
        g.setColor(Color.green);
       // g.fillRect(snakeHead.x * tileSize, snakeHead.y * tileSize, tileSize, tileSize );
        g.fill3DRect(snakeHead.x*tileSize, snakeHead.y*tileSize, tileSize, tileSize, true);
       
        //snake body
        for (int i=0; i< snakeBody.size(); i++){
            Tile snakePart = snakeBody.get(i);
            //g.fillRect(snakePart.x*tileSize, snakePart.y*tileSize, tileSize, tileSize);
            g.fill3DRect(snakePart.x*tileSize, snakePart.y*tileSize, tileSize, tileSize, true);
        }

        //Score
        g.setFont(new Font("Arial", Font.PLAIN,18));
        if(gameOver){
            g.setColor(Color.red);
            g.drawString("Game Over: " + String.valueOf(snakeBody.size()), tileSize - 16, tileSize);
            
        }
        else{
            g.setColor(Color.red);
            g.drawString("Score: " + String.valueOf(snakeBody.size()), tileSize - 16, tileSize);
        }
    }

    
    //define placeFood function, randomly sets the x and y coordinates of the food
    public void placeFood(){
        food.x = random.nextInt(boardWidth/tileSize); //600/24 = 24
        food.y = random.nextInt(boardHeight/tileSize);
    }

    //define a function to detect a collision between the snake and the food
    public boolean collision (Tile tile1, Tile tile2){
        return tile1.x ==tile2.x && tile1.y == tile2.y;

    }

    //define the move()
    public void move(){
        //eat food
        if(collision (snakeHead, food)){
            snakeBody.add(new Tile(food.x, food.y));
            placeFood();
        }
        //snake body, iterate backwards so that each tile needs to catch up to the one before it so that the snake head can move
        for (int i = snakeBody.size()- 1; i >= 0; i--) {
            Tile snakePart = snakeBody.get(i);
            if(i == 0){
                snakePart.x = snakeHead.x;
                snakePart.y = snakeHead.y;
            }
            else{
                Tile prevSnakePart = snakeBody.get(i-1);
                snakePart.x = prevSnakePart.x;
                snakePart.y = prevSnakePart.y;
            }
        }
        //Snake head
        snakeHead.x += velocityX;
        snakeHead.y += velocityY;

        //game over conditions
        for (int i = 0; i < snakeBody.size(); i++) { 
            Tile snakePart= snakeBody.get(i);
            //collide with snake head
            if (collision(snakeHead, snakePart)) {
                gameOver = true;
            }
        }
        //when the snake collides with the wall
        if (snakeHead.x < 0) { // when snake head hits the left wall
        snakeHead.x = (boardWidth / tileSize) - 1; // Come from the right side
        } else if (snakeHead.x >= (boardWidth / tileSize)) {
        snakeHead.x = 0; // Come from the left side
        }

        if (snakeHead.y < 0) {
        snakeHead.y = (boardHeight / tileSize) - 1; // Come from the bottom side
        } else if (snakeHead.y >= (boardHeight / tileSize)) {
        snakeHead.y = 0; // Come from the top side
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move(); //updates the X and Y movements of the snake
        repaint();// calls draw over and over again
        if (gameOver){
            gameLoop.stop();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if(e.getKeyCode() == KeyEvent.VK_UP && velocityY != 1){
            velocityX = 0;
            velocityY = -1;
        } else if (e.getKeyCode() == KeyEvent.VK_DOWN && velocityY != -1) {
            velocityX = 0;
            velocityY = 1;
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT && velocityX != 1) {
            velocityX = -1;
            velocityY = 0;
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT && velocityX != -1) {
            velocityX = 1;
            velocityY = 0;
        }
    }

    //do not need these, just needs to be defined
    @Override
    public void keyTyped(KeyEvent e) {
        // TODO Auto-generated method stub
    }
    @Override
    public void keyReleased(KeyEvent e) {
    }
}
