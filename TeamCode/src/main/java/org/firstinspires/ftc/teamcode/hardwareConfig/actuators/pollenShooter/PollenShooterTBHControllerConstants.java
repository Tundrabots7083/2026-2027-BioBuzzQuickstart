package org.firstinspires.ftc.teamcode.hardwareConfig.actuators.pollenShooter;


public class PollenShooterTBHControllerConstants {
    public double POLLEN_Kp = 0.00005;  //to be tuned for the PID controller
    public double POLLEN_Kf_a = 0.126; // a,b,c represent the values in
    public double POLLEN_Kf_b = 1.93E-04; // a + bx + cx^2
    public double POLLEN_Kf_c = -6.67E-09; // in the feedforward equation
}