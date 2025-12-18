package ge.gtu.ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import ge.gtu.OpenMeteoApi;
import ge.gtu.serialize.SaveInfo;

public class WeatherUI {
    private final OpenMeteoApi client = new OpenMeteoApi();

    private JFrame frame = new JFrame("Weather");
        
    private JTextArea out = new JTextArea(16, 60);
    
    private JTextField latField = new JTextField("41.41", 6);
    private JTextField longField = new JTextField("44.50", 6);
    private JCheckBox temp = new JCheckBox("temperature_2m", true);
    private JCheckBox windSpeed = new JCheckBox("wind_speed_10m", true);
    private JCheckBox windDir = new JCheckBox("wind_direction_10m", true);
    private JCheckBox code = new JCheckBox("weather_code", false);
    private JCheckBox day = new JCheckBox("is_day", true);
    
    private JButton b1 = new JButton("Check");

    JButton save1 = new JButton("Save 1");
    JButton save2 = new JButton("Save 2");
    JButton save3 = new JButton("Save 3");

    JButton load1 = new JButton("Load 1");
    JButton load2 = new JButton("Load 2");
    JButton load3 = new JButton("Load 3");
    String currentOutput;

    public void show(){
        
        JPanel params = new JPanel();
        JPanel top = new JPanel(new BorderLayout());
        JPanel coords = new JPanel();

        JPanel bottom = new JPanel();
        JPanel saveButtons = new JPanel();
        JPanel loadButtons = new JPanel();

        save1.addActionListener(e -> save(1));
        save2.addActionListener(e -> save(2));
        save3.addActionListener(e -> save(3));

        saveButtons.add(save1, BorderLayout.WEST);
        saveButtons.add(save2, BorderLayout.CENTER);
        saveButtons.add(save3, BorderLayout.EAST);

        load1.addActionListener(e -> load(1));
        load2.addActionListener(e -> load(2));
        load3.addActionListener(e -> load(3));

        loadButtons.add(load1, BorderLayout.WEST);
        loadButtons.add(load2, BorderLayout.CENTER);
        loadButtons.add(load3, BorderLayout.EAST);

        bottom.add(saveButtons, BorderLayout.NORTH);
        bottom.add(loadButtons, BorderLayout.SOUTH);


        out.setEditable(false);
        out.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        coords.add(new JLabel("Latitude: "));
        
        coords.add(latField);

        coords.add(new JLabel("Longitude: "));
        
        coords.add(longField);

        b1.addActionListener(e -> fetch());

        params.setBorder(BorderFactory.createTitledBorder("Parameters"));

        params.add(temp);
        params.add(windSpeed);
        params.add(windDir);
        params.add(code);
        params.add(day);

        

        top.add(coords, BorderLayout.NORTH);
        top.add(params, BorderLayout.CENTER);
        
        top.add(b1, BorderLayout.EAST);

        frame.add(top, BorderLayout.NORTH);
        frame.add(bottom, BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new JScrollPane(out));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        updateButtonStates();
    }

    private void fetch(){
        try {
            double lat = Double.parseDouble(latField.getText().trim());
            double lon = Double.parseDouble(longField.getText().trim());

            List<String> p = new ArrayList<>();

            if(temp.isSelected()) p.add("temperature_2m");
            if(windSpeed.isSelected()) p.add("wind_speed_10m");
            if(windDir.isSelected()) p.add("wind_direction_10m");
            if(code.isSelected()) p.add("weather_code");
            if(day.isSelected()) p.add("is_day");

            String r = client.fetch(lat, lon, p);

            Gson gson = new Gson();
            JsonObject root = gson.fromJson(r, JsonObject.class);
            JsonObject current = root.getAsJsonObject("current");
            JsonObject units = root.getAsJsonObject("current_units");
            StringBuilder sb = new StringBuilder();

            String[] FIELDS = {
                "temperature_2m",
                "wind_speed_10m",
                "wind_direction_10m",
                "weather_code",
                "is_day"
            };

            sb.append("Location: \n");
            sb.append("Lat: ").append(root.get("latitude").getAsDouble()).append("\n");
            sb.append("Long: ").append(root.get("longitude").getAsDouble()).append("\n");

            sb.append("Time: ").append(root.get("timezone").getAsString()).append("\n\n");
            sb.append("Current weather:\n");

            for(String field : FIELDS){
                if(!current.has(field)) continue;
                sb.append(field).append(" - ");
                sb.append(current.get(field).getAsString()).append(" ");
                if(units.has(field)){
                    sb.append(units.get(field).getAsString());
                }
                sb.append("\n");
            }
            currentOutput = sb.toString();
            out.setText(currentOutput);
        } catch (Exception e) {
            System.err.println("Errors occured: " + e.toString());
        }
    }
    private void save(int saveSlot){
        try{
            SaveInfo.save(currentOutput, saveSlot);
            SwingUtilities.invokeLater(this::updateButtonStates);
        } catch (Exception e){
            System.err.println("Errors occured: " + e.toString());
        }
    }
    private void load(int saveSlot){
        try{
            currentOutput = SaveInfo.load(saveSlot);
            out.setText(currentOutput);
        } catch (Exception e){
            System.err.println("Errors occured: " + e.toString());
        }
    }
    public void updateButtonStates(){
        load1.setEnabled(new File("save1.sav").exists());
        load2.setEnabled(new File("save2.sav").exists());
        load3.setEnabled(new File("save3.sav").exists());
    }
}
