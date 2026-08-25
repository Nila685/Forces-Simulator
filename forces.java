// FileName: forces.java
// Author: Nila Mathivannan
// Purpose: Intend to aid students with the physics concept of forces
// Date Created: 2025/12/5
// Version: 1.76

// import required libraries to create certain object and use methods
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// forces class which implements actionListener in order to "hear" certain inputs
public class forces implements ActionListener{
    
    // Create the frame and the panel for the forces animation simulator
    JFrame theFrame = new JFrame("Forces Simulation");
    forcesAnimation theAnimationPanel = new forcesAnimation();

    // Create panel for the home, help, and about screens
    JPanel homePanel = new JPanel(null);
    JPanel helpPanel = new JPanel(null);
    JPanel aboutPanel = new JPanel(null);

    // Simulation, Help, About, and Go Back Button variables
    JButton buttonSimulation;
    JButton buttonHelp;
    JButton buttonAbout;
    JButton buttonBackFromHelp;
    JButton buttonBackFromAbout;

    // Timer at 48fps
    Timer theTimer = new Timer(21, this);
    
    // SET UP PARAMETER LABELS/SLIDERS/VARIABLES/DROPDOWNS
    
    // Mass
    JLabel massLabel = new JLabel("Mass (kg)");
    JSlider massSlider = new JSlider(1, 100, 50);
    JLabel massValueLabel = new JLabel("10.0 kg");

    // Applied Force
    JLabel appForceLabel = new JLabel("Force (N)");
    JSlider appForceSlider = new JSlider(0, 200, 80);
    JLabel appForceValueLabel = new JLabel("100 N");

    // Time
    JLabel timeLabel = new JLabel("Time (s)");
    JSlider timeSlider = new JSlider(1, 50, 10);
    JLabel timeValueLabel = new JLabel("1.0 s");

    // variales to store the current total amount of time past in a simulation
    double elapsedMs;
    double elapsedSec;

    // variable to store the amount of time accelerating
    double timeAccelerating;

    JLabel staticLabel = new JLabel("Static Coefficient: ");
    JLabel kineticLabel = new JLabel("Kinetic Coefficient: ");

    // Lists and labels to be used for the drop down for object/floor materials
    String[] strObjectMaterial = {"Wood", "Ice", "Rubber", "Tile"};
    JLabel objectMaterialLabel = new JLabel("Object Material");
    JLabel floorMaterialLabel = new JLabel("Floor Material");
    String[] strFloorMaterial = {"Wood", "Ice", "Rubber", "Tile"};
    String strChosenObject = "Wood"; // Initialise Object to wood
    String strChosenFloor = "Wood"; // Initialise Floor to wood

    // Create combo box object (drop down)
    JComboBox<String> objectMaterials = new JComboBox<>(strObjectMaterial);
    JComboBox<String> floorMaterials = new JComboBox<>(strFloorMaterial);

    // Start all the parameter values as null/nothing
    double dblMass = Double.NaN;
    double dblTime = Double.NaN;
    double dblAppForce = Double.NaN;
    double dblCoStaticFriction = Double.NaN;
    double dblCoKineticFriction = Double.NaN;
    double dblNormalForce = Double.NaN;
    double dblStaticFriction = Double.NaN;
    double dblKineticFriction = Double.NaN;
    double dblAcceleration = Double.NaN;
    double dblDisplacement = Double.NaN;

    // Boolean variables to check if the parameters are valid
    boolean boolMass = false;
    boolean boolAppForce = false;
    boolean boolTime = false;
    boolean willMove;
    
    // Animation timing and kinematics
    double animationStartTime = 0;
    double animationDurationMs = 0;

    // Button to start/stop the animation simulator
    JButton theButton = new JButton("Start Animation");
    
    // method to indicate whether an action event has occured and perform an action depending on which action was performed
    public void actionPerformed(ActionEvent evt){
        // if the timer is the source of event calculate the elapsed time by getting the current time in miliseconds and subtracting the start of the animation time
        if(evt.getSource() == theTimer){
            // Check if animation duration has been exceeded
            elapsedMs = System.currentTimeMillis() - animationStartTime;
            if(elapsedMs >= animationDurationMs){ // if the elapsed time is greater/equal to the total animation duration time, stop the timer
                theTimer.stop();
                theButton.setText("Start Animation");
                theAnimationPanel.showGraphics = false;
            }else{
                // Calculate elapsed time in seconds
                elapsedSec = elapsedMs / 1000.0;
                // Time spent accelerating (after overcoming static friction)
                timeAccelerating = elapsedSec;
                
                if(timeAccelerating <= 0){
                    // Box is still overcoming static friction (has not moved)
                    theAnimationPanel.dblDisp = 0;
                }else{
                    // Use kinematic equation: s = 0.5 * a * t ^ 2 (starting from rest after static friction has been overcome)
                    theAnimationPanel.dblDisp = 0.5 * dblAcceleration * Math.pow(timeAccelerating, 2);
                }
                // Give elapsed time to animation panel to display it
                theAnimationPanel.animationElapsedMs = elapsedMs;
                theAnimationPanel.repaint();
            }
        // if the source of the event in the start/stop animation button validate the input parameters and change the button state
        }else if(evt.getSource() == theButton){
            validateMass();
            validateAppForce();
            validateTime();
            updateButtonState();

            // if the timer was initially running and is clicked, stop the timer
            if(theTimer.isRunning()){
                theTimer.stop();
                theButton.setText("Start Animation");

            // if the button was clicked and the timer was not initially running, start the timer and get force calculations
            }else{
                coefficientCalculator();
                theAnimationPanel.strChosenObject = strChosenObject;
                theAnimationPanel.strChosenFloor = strChosenFloor;
                willMove = forceCalculations();
                theAnimationPanel.showGraphics = willMove; // Give theAnimationPanel input on if the object will move
                if(!willMove){
                    // don't show graphics and notify user with an information dialog window/message
                    theButton.setText("Start Animation");
                    JOptionPane.showMessageDialog(theFrame, "Applied force is not enough to overcome static friction. Object will not move.", "Insufficient Force", JOptionPane.INFORMATION_MESSAGE);
                }else{
                    // start animation and keep track of the duration
                    theButton.setText("Stop Animation");
                    animationStartTime = System.currentTimeMillis();
                    animationDurationMs = (dblTime * 1000);
                    
                    theTimer.start(); // start the timer
                }
            }
        }

        // Home, Help, About and Go Back button handling
        else if(evt.getSource() == buttonSimulation){
            theFrame.setContentPane(theAnimationPanel);
            theFrame.pack();
            popUp(); // show parameters dialog when entering simulation
        }else if(evt.getSource() == buttonHelp){
            theFrame.setContentPane(helpPanel);
            theFrame.pack();
        }else if(evt.getSource() == buttonAbout){
            theFrame.setContentPane(aboutPanel);
            theFrame.pack();
        }else if(evt.getSource() == buttonBackFromHelp){
            theFrame.setContentPane(homePanel);
            theFrame.pack();
        }else if(evt.getSource() == buttonBackFromAbout){
            theFrame.setContentPane(homePanel);
            theFrame.pack();
        }

    }

    // method to calculate the static/kinetic coefficient depending on the chosen object/floor material
    public void coefficientCalculator(){
        strChosenObject = objectMaterials.getSelectedItem().toString();
        strChosenFloor = floorMaterials.getSelectedItem().toString();
        if(strChosenObject.equals("Wood") && strChosenFloor.equals("Wood")){
            dblCoStaticFriction = 0.5;
            dblCoKineticFriction = 0.3;
        }else if(strChosenObject.equals("Ice") && strChosenFloor.equals("Ice")){
            dblCoStaticFriction = 0.03;
            dblCoKineticFriction = 0.02;
        }else if(strChosenObject.equals("Rubber") && strChosenFloor.equals("Rubber")){
            dblCoStaticFriction = 1.10;
            dblCoKineticFriction = 0.8;
        }else if(strChosenObject.equals("Tile") && strChosenFloor.equals("Tile")){
            dblCoStaticFriction = 0.6;
            dblCoKineticFriction = 0.4;
        }else if((strChosenObject.equals("Wood") && strChosenFloor.equals("Ice")) || (strChosenObject.equals("Ice") && strChosenFloor.equals("Wood"))){
            dblCoStaticFriction = 0.1;
            dblCoKineticFriction = 0.05;
        }else if((strChosenObject.equals("Wood") && strChosenFloor.equals("Rubber")) || (strChosenObject.equals("Rubber") && strChosenFloor.equals("Wood"))){
            dblCoStaticFriction = 0.9;
            dblCoKineticFriction = 0.7;
        }else if((strChosenObject.equals("Wood") && strChosenFloor.equals("Tile")) || (strChosenObject.equals("Tile") && strChosenFloor.equals("Wood"))){
            dblCoStaticFriction = 0.45;
            dblCoKineticFriction = 0.28;
        }else if((strChosenObject.equals("Ice") && strChosenFloor.equals("Rubber")) || (strChosenObject.equals("Rubber") && strChosenFloor.equals("Ice"))){
            dblCoStaticFriction = 0.12;
            dblCoKineticFriction = 0.07;
        }else if((strChosenObject.equals("Ice") && strChosenFloor.equals("Tile")) || (strChosenObject.equals("Tile") && strChosenFloor.equals("Ice"))){
            dblCoStaticFriction = 0.08;
            dblCoKineticFriction = 0.04;
        }else if((strChosenObject.equals("Rubber") && strChosenFloor.equals("Tile")) || (strChosenObject.equals("Tile") && strChosenFloor.equals("Rubber"))){
            dblCoStaticFriction = 0.65;
            dblCoKineticFriction = 0.45;
        }else{
            dblCoStaticFriction = Double.NaN;
            dblCoKineticFriction = Double.NaN;
        }

    }

    // method to do all the force calculations
    public boolean forceCalculations(){
        dblNormalForce = dblMass * 9.8;
        dblStaticFriction = dblCoStaticFriction * dblNormalForce;

        // Object does not have enough applied force to move
        if(dblAppForce <= dblStaticFriction){
            return false;

        // object has enough force to move
        }else{
            dblKineticFriction = dblCoKineticFriction * dblNormalForce;
            dblAcceleration = (dblAppForce - dblKineticFriction) / dblMass;
            dblDisplacement = (1.0/2.0) * dblAcceleration * Math.pow(dblTime, 2);
            theAnimationPanel.dblDisp = dblDisplacement;
        }

        // return true if the object can move
        return true;
    }


    // check if the mass is valid
    public void validateMass(){
        // massSlider stores mass * 10, so convert it (0.1 - 20.0 kg)
        dblMass = massSlider.getValue() / 10.0;
        if(dblMass > 0){
            boolMass = true;
        }else{
            boolMass = false;
        }
        updateButtonStateAndCoefficients(); // update the button state and the value of static/kinetic friction
    }

    // check if the applied force is valid
    public void validateAppForce(){
        // appforce value is between 0-1000N
        dblAppForce = appForceSlider.getValue();
        if(dblAppForce > 0){
            boolAppForce = true;
        }else{
            boolAppForce = false;
        }
        updateButtonStateAndCoefficients(); // update the button state and the value of static/kinetic friction
    }

    // check if the time is valid
    public void validateTime(){
        // timeSlider stores time * 10 so it must b converted (0.1 - 5.0 s)
        dblTime = timeSlider.getValue() / 10.0;
        if(dblTime > 0){
            boolTime = true;
        }else{
            boolTime = false;
        }
        updateButtonStateAndCoefficients(); // update the button state and the value of static/kinetic friction
    }

    // method to update the state of the button
    public void updateButtonState(){
        // if all parameters are valid allow for the go/start animation button to be enabled
        if(boolMass && boolAppForce && boolTime){
            theButton.setEnabled(true);

        // if one or more parameters are invalid allow for the go/start animation button to be disabled
        }else{
            theButton.setEnabled(false);
        }
    }

    // method to update the static/kinetic coefficients of friction and the state of the button
    public void updateButtonStateAndCoefficients(){
        updateButtonState();
        if(boolMass && boolAppForce && boolTime){
            coefficientCalculator();
            // display the static/kinetic coeff. of friction on the the dialog screen
            staticLabel.setText("Static Coefficient: " + dblCoStaticFriction);
            kineticLabel.setText("Kinetic Coefficient: " + dblCoKineticFriction);
        }else{
            // if all parameters have not been fully completed show the static/kinetic coeff. of friction as null
            staticLabel.setText("Static Coefficient: -");
            kineticLabel.setText("Kinetic Coefficient: -");
        }
    }

    // method to create the dialog to get user inputs
    public void popUp(){
        JDialog theDialog = new JDialog(theFrame, "Simulation Parameters", false);
        theDialog.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        theDialog.setSize(400, 480);
        theDialog.setResizable(false);
        theDialog.setLayout(null);

        // set location/size of mass labels/sliders
        massLabel.setSize(120, 30);
        massLabel.setLocation(20, 20);
        massSlider.setSize(150, 30);
        massSlider.setLocation(180, 20);
        massSlider.setMajorTickSpacing(50);
        massSlider.setPaintTicks(true);
        massValueLabel.setSize(80, 30);
        massValueLabel.setLocation(340, 20);
        theDialog.add(massLabel);
        theDialog.add(massSlider);
        theDialog.add(massValueLabel);

        // set location/size of applied force labels/sliders
        appForceLabel.setSize(120, 30);
        appForceLabel.setLocation(20, 70);
        appForceSlider.setSize(150, 30);
        appForceSlider.setLocation(180, 70);
        appForceSlider.setMajorTickSpacing(200);
        appForceSlider.setPaintTicks(true);
        appForceValueLabel.setSize(80, 30);
        appForceValueLabel.setLocation(340, 70);
        theDialog.add(appForceLabel);
        theDialog.add(appForceSlider);
        theDialog.add(appForceValueLabel);

        // set location/size of time labels/sliders
        timeLabel.setSize(120, 30);
        timeLabel.setLocation(20, 120);
        timeSlider.setSize(150, 30);
        timeSlider.setLocation(180, 120);
        timeSlider.setMajorTickSpacing(10);
        timeSlider.setPaintTicks(true);
        timeValueLabel.setSize(80, 30);
        timeValueLabel.setLocation(340, 120);
        theDialog.add(timeLabel);
        theDialog.add(timeSlider);
        theDialog.add(timeValueLabel);

        // object material drop down and labels (set location and size)
        objectMaterials.setSize(150, 30);
        objectMaterials.setLocation(180, 170);
        objectMaterialLabel.setSize(120, 30);
        objectMaterialLabel.setLocation(20, 170);
        objectMaterials.addActionListener(this);
        theDialog.add(objectMaterialLabel);
        theDialog.add(objectMaterials);

        // floor material drop drop and labels (set location and size)
        floorMaterials.setSize(150, 30);
        floorMaterials.setLocation(180, 220);
        floorMaterialLabel.setSize(120, 30);
        floorMaterialLabel.setLocation(20, 220);
        floorMaterials.addActionListener(this);
        theDialog.add(floorMaterialLabel);
        theDialog.add(floorMaterials);

        // set location and size of the static coeff. of friction label
        staticLabel.setSize(200, 30);
        staticLabel.setLocation(20, 270);
        theDialog.add(staticLabel);

        // set location and size of the kinetic coeff. of friction label
        kineticLabel.setSize(200, 30);
        kineticLabel.setLocation(20, 320);
        theDialog.add(kineticLabel);


        // set location and size of the start/stop animation button
        theButton.setSize(120, 40);
        theButton.setLocation(140, 370);
        theButton.setEnabled(false);
        theDialog.add(theButton);
        theButton.addActionListener(this);

        // continually check for user input for the mass
        massSlider.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent e) {
                validateMass(); // check if the mass is valid
                massValueLabel.setText(String.format("%.1f kg", dblMass)); // change the mass label
            }
        });

        // continually check for user input for the applied force
        appForceSlider.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent e) {
                validateAppForce(); // check if the applied force is valid
                appForceValueLabel.setText(String.format("%d N", (int) dblAppForce)); // change the applied force label
            }
        });

        // continually check for user input for the time
        timeSlider.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent e) {
                validateTime(); // check if the time is valid
                timeValueLabel.setText(String.format("%.1f s", dblTime)); // change the time label
            }
        });

        // set the parameter dialog as visible and the location relative to the frame of the main panel
        theDialog.setLocationRelativeTo(theFrame);
        theDialog.setVisible(true);
    }

    // Constructor
    public forces(){
        // set the size of animation/home/help/about panels
        theAnimationPanel.setPreferredSize(new Dimension(960, 540));
        homePanel.setPreferredSize(new Dimension(960, 540));
        helpPanel.setPreferredSize(new Dimension(960, 540));
        aboutPanel.setPreferredSize(new Dimension(960, 540));

        // Create home screen with 3 buttons (simulation, help, and about)
        homePanel.setLayout(null);
        buttonSimulation = new JButton("Simulation");
        buttonHelp = new JButton("Help");
        buttonAbout = new JButton("About");

        buttonSimulation.setSize(200, 50);
        buttonSimulation.setLocation(380, 180);
        buttonHelp.setSize(200, 50);
        buttonHelp.setLocation(380, 250);
        buttonAbout.setSize(200, 50);
        buttonAbout.setLocation(380, 320);

        homePanel.add(buttonSimulation);
        homePanel.add(buttonHelp);
        homePanel.add(buttonAbout);

        // help panel content
        helpPanel.setLayout(null);
        JLabel helpLabel = new JLabel("<html>To Use the Forces Simulation, simply press the simulation button on the home screen.<br/>Use the sliders to set parameters such as mass, applied force, time, and material for the object/floor.<br/>You may also check out the about page found on the main screen.<br/>Click on the Go Back Button to go back to the Home Screen");
        helpLabel.setSize(900, 200);
        buttonBackFromHelp = new JButton("Go Back");
        buttonBackFromHelp.setBounds(20, 240, 100, 30);
        helpPanel.add(helpLabel);
        helpPanel.add(buttonBackFromHelp); // add a go back to home screen button to the help screen

        // about panel content
        aboutPanel.setLayout(null);
        JLabel aboutLabel = new JLabel("<html>Forces Simulation was made by Nila Mathivannan, a grade 12 student at St. Augustine.<br/>Throughout the years in Mr. Cadawas' classes, Nila has been able to learn Computer Science in a way which is both engaging and challenging.<br/>Thanks to Mr. Cadawas, Nila has chosen to apply for Computer Engineering as her undergraduate and will try her best to make Mr. Cadawas proud!<br/>Version 1.76.<br/>Click on the Go Back Button to go back to the Home Screen");
        aboutLabel.setSize(900, 200);
        buttonBackFromAbout = new JButton("Go Back");
        buttonBackFromAbout.setBounds(20, 240, 100, 30);
        aboutPanel.add(aboutLabel);
        aboutPanel.add(buttonBackFromAbout); // add a go back to home screen button to the about screen

        // add actionlisteners to all the buttons on the homescreen and the go back buttons
        buttonSimulation.addActionListener(this);
        buttonHelp.addActionListener(this);
        buttonAbout.addActionListener(this);
        buttonBackFromHelp.addActionListener(this);
        buttonBackFromAbout.addActionListener(this);

        // display home screen initially
        theFrame.setContentPane(homePanel);

        theFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // close the program if the close button is clicked
        theFrame.pack();
        theFrame.setResizable(false); // make the main panel unable to resize
        theFrame.setVisible(true);

    }

    // main method
    public static void main(String[] args){
        new forces(); // creates the main Forces simulation window and boots the program
    }
}