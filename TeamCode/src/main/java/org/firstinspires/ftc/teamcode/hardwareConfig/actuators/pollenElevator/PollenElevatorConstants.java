package org.firstinspires.ftc.teamcode.hardwareConfig.actuators.pollenElevator;

public class PollenElevatorConstants {
    public String name = "PollenElevator";
    // Servo positions (0 to 1) at the two ends of the elevator's travel.
    // Find them with the shooter test: nudge the height to the lowest and highest it can safely go.
    public double lowestPosition = 0.40;  //NEEDS TUNING
    public double highestPosition = 0.60; //NEEDS TUNING
    // The shot's angle (degrees above flat) at those two positions. Measure with a phone level app.
    public double lowestAngle = 30;  //NEEDS TUNING
    public double highestAngle = 60; //NEEDS TUNING
    public double resetAngle = 30; // degrees - where reset() sends it (lowest is safest for driving)
}