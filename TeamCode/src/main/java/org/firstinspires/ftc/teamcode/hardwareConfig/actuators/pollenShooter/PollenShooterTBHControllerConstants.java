package org.firstinspires.ftc.teamcode.hardwareConfig.actuators.pollenShooter;


public class PollenShooterTBHControllerConstants {
    public double velocityKp = 0.00005;  //to be tuned for the PID controller
    public double powerCurveA = 0.08; // a,b,c represent the values in
    public double powerCurveB = 1.15E-04; // a + bx + cx^2
    public double powerCurveC = 1.03E-08; // in the feedforward equation
}