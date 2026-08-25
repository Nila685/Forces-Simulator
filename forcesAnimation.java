// FileName: forcesAnimation.java
// Author: Nila Mathivannan
// Purpose: Intend to aid students with the physics concept of forces (Graphical Aspect)
// Date Created: 2025/12/5
// Version: 1.89

import javax.swing.*;
import java.awt.*;
import javax.imageio.ImageIO;
import java.io.*;
import java.awt.image.BufferedImage;


public class forcesAnimation extends JPanel{
   
    // Properties (x, y coordinates) and lengths for the displacement line
    double dblLineBeginningX;
    double dblLineY;
    double dblLineLength;
    double dblLineEndX;

    // Variables to store how many pixels the box should move per meter
    double dblPixelPerMeter;
    double dblScaledTotalDisp;
    double totalDispEndX;

    // Variables to ensure correct/valid displacement
    double dblMaxDisplayDisplacement;
    double dblScaledDisp;

    // Variable for the x coordinate of the box
    double dblBoxX;

    // Variables that were passed in by the forces object
    double dblDisp;
    boolean showGraphics;
    String strChosenFloor;
    String strChosenObject;

    // Varaibles to store the buffered images of all the materials
    BufferedImage theWood;
    BufferedImage theIce;
    BufferedImage theRubber;
    BufferedImage theTile;
    
    // Variables to store the elapsed time of the animation and the total displacement of the box
    double animationElapsedMs = 0;
    double dblTotalDisplacement = 0;
    double elapsedSec;

    // Overriding the original way the JPanel paints
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // if the box has the enough applied for to move, the graphics will show
        if(showGraphics == true){
            
            // Set the length and position of the displacement line
            dblLineBeginningX = 100;
            dblLineY = 300;
            dblLineLength = 800;
            dblLineEndX = dblLineBeginningX + dblLineLength;
            
            // Draw the displacement line
            g2d.setColor(Color.PINK);
            g2d.setStroke(new BasicStroke(8));
            g2d.drawLine((int) dblLineBeginningX, (int) dblLineY, (int) dblLineEndX, (int) dblLineY);
            
            // Increment 2 pixels per meter
            dblPixelPerMeter = dblLineLength / 400;
            dblScaledTotalDisp = dblTotalDisplacement * dblPixelPerMeter;
            totalDispEndX = dblLineBeginningX + dblScaledTotalDisp;

            // Draw the start line
            g2d.setColor(Color.ORANGE);
            g2d.drawLine((int) totalDispEndX, (int) dblLineY - 30, (int) totalDispEndX, (int) dblLineY + 30);
            
            // maximum displacement that can be portrayed on the screen
            dblMaxDisplayDisplacement = 400;
            dblScaledDisp = Math.min(dblDisp, dblMaxDisplayDisplacement) * dblPixelPerMeter; // determines whether the actual displacement can be used for the box animation or the cap of 1000m
            dblBoxX = dblLineBeginningX + dblScaledDisp - 40; // Center the box on the displacement line
            
            // Draw the box
            g2d.setColor(Color.RED);
            g2d.fillRect((int) dblBoxX, (int) dblLineY - 40, 80, 80);
            
            // elapsed time in seconds
            elapsedSec = animationElapsedMs / 1000.0;
            
            // set and draw the distance travelled to the screen
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 16));
            g2d.drawString(String.format("Distance Traveled: %.2f m", dblDisp), 50, 100);
            
            // display the floor and object material labels
            g2d.drawString(String.format("Object Material: " + strChosenObject), 760, 105);
            g2d.drawString(String.format("Floor Material: " + strChosenFloor), 760, 180);

            // draw image of object/floor material to the screen to visualise the simulation better
            if(strChosenObject.equals("Wood") && strChosenFloor.equals("Wood")){
                g2d.drawImage(theWood, 700, 75, null);
                g2d.drawImage(theWood, 700, 150, null);
            
            }else if(strChosenObject.equals("Ice") && strChosenFloor.equals("Ice")){
                g2d.drawImage(theIce, 700, 75, null);
                g2d.drawImage(theIce, 700, 150, null);

            }else if(strChosenObject.equals("Rubber") && strChosenFloor.equals("Rubber")){
                g2d.drawImage(theRubber, 700, 75, null);
                g2d.drawImage(theRubber, 700, 150, null);
           
            }else if(strChosenObject.equals("Tile") && strChosenFloor.equals("Tile")){
                g2d.drawImage(theTile, 700, 75, null);
                g2d.drawImage(theTile, 700, 150, null);

            }else if(strChosenObject.equals("Wood") && strChosenFloor.equals("Ice")){
                g2d.drawImage(theWood, 700, 75, null);
                g2d.drawImage(theIce, 700, 150, null);

            }else if(strChosenObject.equals("Ice") && strChosenFloor.equals("Wood")){
                g2d.drawImage(theIce, 700, 75, null);
                g2d.drawImage(theWood, 700, 150, null);

            }else if(strChosenObject.equals("Wood") && strChosenFloor.equals("Rubber")){
                g2d.drawImage(theWood, 700, 75, null);
                g2d.drawImage(theRubber, 700, 150, null);

            }else if(strChosenObject.equals("Rubber") && strChosenFloor.equals("Wood")){
                g2d.drawImage(theRubber, 700, 75, null);
                g2d.drawImage(theWood, 700, 150, null);

            }else if(strChosenObject.equals("Wood") && strChosenFloor.equals("Tile")){
                g2d.drawImage(theWood, 700, 75, null);
                g2d.drawImage(theTile, 700, 150, null);

            }else if(strChosenObject.equals("Tile") && strChosenFloor.equals("Wood")){
                g2d.drawImage(theTile, 700, 75, null);
                g2d.drawImage(theWood, 700, 150, null);

            }else if(strChosenObject.equals("Ice") && strChosenFloor.equals("Rubber")){
                g2d.drawImage(theIce, 700, 75, null);
                g2d.drawImage(theRubber, 700, 150, null);

            }else if(strChosenObject.equals("Rubber") && strChosenFloor.equals("Ice")){
                g2d.drawImage(theRubber, 700, 75, null);
                g2d.drawImage(theIce, 700, 150, null);

            }else if(strChosenObject.equals("Ice") && strChosenFloor.equals("Tile")){
                g2d.drawImage(theIce, 700, 75, null);
                g2d.drawImage(theTile, 700, 150, null);

            }else if(strChosenObject.equals("Tile") && strChosenFloor.equals("Ice")){
                g2d.drawImage(theTile, 700, 75, null);
                g2d.drawImage(theIce, 700, 150, null);

            }else if(strChosenObject.equals("Rubber") && strChosenFloor.equals("Tile")){
                g2d.drawImage(theRubber, 700, 75, null);
                g2d.drawImage(theTile, 700, 150, null);

            }else if(strChosenObject.equals("Tile") && strChosenFloor.equals("Rubber")){
                g2d.drawImage(theTile, 700, 75, null);
                g2d.drawImage(theRubber, 700, 150, null);

            }

            // if actual displacement surpasses max displacement, show cutoff warning
            if(dblDisp > dblMaxDisplayDisplacement){
                g2d.setColor(Color.MAGENTA);
                g2d.drawString("(Display cut off due to screen size)", 50, 125);
                g2d.setColor(Color.BLACK);
                g2d.drawString(String.format("Time Elapsed: %.2f s", elapsedSec), 50, 180);
            }else{
                g2d.drawString(String.format("Time Elapsed: %.2f s", elapsedSec), 50, 150);
            }
        }
        
    }

    //Constructor
    public forcesAnimation(){
        super();

        // load all the images for the object/floor materials
        InputStream imageStream = null;
        imageStream = this.getClass().getResourceAsStream("wood.png");
        try{
            theWood = ImageIO.read(imageStream);
        }catch(IOException e){
            System.out.println("Unable to print");
        }
        
        imageStream = this.getClass().getResourceAsStream("ice.png");
        try{
            theIce = ImageIO.read(imageStream);
        }catch(IOException e){
            System.out.println("Unable to print");
        }

        imageStream = this.getClass().getResourceAsStream("rubber.png");
        try{
            theRubber = ImageIO.read(imageStream);
        }catch(IOException e){
            System.out.println("Unable to print");
        }

        imageStream = this.getClass().getResourceAsStream("tile.png");
        try{
            theTile = ImageIO.read(imageStream);
        }catch(IOException e){
            System.out.println("Unable to print");
        }
    }

}
