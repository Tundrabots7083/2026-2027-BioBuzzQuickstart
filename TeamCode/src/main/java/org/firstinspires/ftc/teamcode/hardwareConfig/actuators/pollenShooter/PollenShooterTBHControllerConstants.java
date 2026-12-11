package org.firstinspires.ftc.teamcode.hardwareConfig.actuators.pollenShooter;


public class PollenShooterTBHControllerConstants {
    public double velocityKp = 0.00005;  //to be tuned for the PID controller
    public double powerCurveA = 0.0662; // a,b,c represent the values in
    public double powerCurveB = 3E-04; // a + bx + cx^2
    public double powerCurveC = -5.68E-08; // in the feedforward equation
}