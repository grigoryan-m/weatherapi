package ge.gtu;

import javax.swing.SwingUtilities;

import ge.gtu.ui.WeatherUI;

public class App 
{
    public static void main( String[] args )
    {
        SwingUtilities.invokeLater(() -> new WeatherUI().show());
    }
}
