package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;


@Config
public class TeamColor {
    public enum Teams{
        RED,
        BLUE;
    }
    public enum TipOrientation{
        LEFT,
        RIGHT;
    }
    public static TipOrientation currentTipOrientation = TipOrientation.RIGHT;
    public static Teams currentTeamColor = Teams.RED;
    public static TipOrientation getCurrentTipOrientation(){
        return currentTipOrientation;
    }
    public static Teams getCurrentTeamColor(){
        return currentTeamColor;
    }
    public static final Set<Integer> blueIDS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(38,39,40,41,42,43,44,45)));
    public static final Set<Integer> redIDS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(30,31,32,33,34,35,36,37)));
    public static void switchTeams(){
        switch (currentTeamColor){
            case RED:
                currentTeamColor = Teams.BLUE;
                break;
            case BLUE:
                currentTeamColor = Teams.RED;
                break;
        }
    }
    public static void switchOrientation(){
        switch (currentTipOrientation){
            case LEFT:
                currentTipOrientation = TipOrientation.RIGHT;
                break;
            case RIGHT:
                currentTipOrientation = TipOrientation.LEFT;
                break;
        }
    }
    public static Set<Integer> getAllianceIds(){
        if (currentTeamColor == Teams.RED){
            return redIDS;
        }
        return blueIDS;
    }
    public static boolean isAllianceTag(int id){
        return getAllianceIds().contains(id);
    }
    public static boolean isHiveTag(int id){
        return redIDS.contains(id) || blueIDS.contains(id);
    }
    public static void update(Telemetry telemetry){
        telemetry.addData("current team color: ",currentTeamColor);
        telemetry.addData("alliance ids: ", getAllianceIds());
        telemetry.addData("tip orientation: ", currentTipOrientation);
    }
}
