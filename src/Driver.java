import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

import org.openstreetmap.gui.jmapviewer.Coordinate;
import org.openstreetmap.gui.jmapviewer.JMapViewer;
import org.openstreetmap.gui.jmapviewer.MapPolygonImpl;


public class Driver {
	
	// Declare class data
	private static JMapViewer mapViewer;
	private static JButton playButton;
	private static JCheckBox stopsBox;
	private static JComboBox<String> timeBox;
	private static Timer timer;
	private static ArrayList<TripPoint> points;
	private static IconMarker raccoon;
	private static int drawn;

    public static void main(String[] args) throws FileNotFoundException, IOException {
    	
    	System.setProperty("http.agent", "TaswarHamidTripMap/1.0 (student project)");
    	
    	// Read file and call stop detection
    	TripPoint.readFile("triplog.csv");
    	TripPoint.h1StopDetection();
    	
    	// Set up frame, include your name in the title
    	JFrame frame = new JFrame("Taswar Hamid - Trip Map");
    	frame.setSize(1000, 700);
    	frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    	frame.setLayout(new BorderLayout());
        
        // Set up Panel for input selections
    	JPanel topPanel = new JPanel();
    	
        // Play Button
    	playButton = new JButton("Play"); 
    	
        // CheckBox to enable/disable stops
    	stopsBox = new JCheckBox("Include stops");
    	stopsBox.setSelected(false);
    	
        // ComboBox to pick animation time
    	String[] seconds = {"15", "30", "60", "90"};
    	timeBox = new JComboBox<String>(seconds);
    	
        // Add all to top panel
    	topPanel.add(timeBox);
    	topPanel.add(stopsBox);
    	topPanel.add(playButton);
        
        // Set up mapViewer
    	mapViewer = new JMapViewer();
    	
    	frame.add(topPanel, BorderLayout.NORTH);
    	frame.add(mapViewer, BorderLayout.CENTER);
        
        // Add listeners for GUI components
        playButton.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
        		animate();
        	}
        });

        // Set the map center and zoom level
    	mapViewer.setDisplayPosition(new Coordinate(34.5, -105.5), 5);
    	
    	frame.setVisible(true);
        
    }
    
    // Animate the trip based on selections from the GUI components
    private static void animate() {
    	if (timer != null) {
    		timer.stop();
    	}

    	mapViewer.removeAllMapMarkers();
    	mapViewer.removeAllMapPolygons();

    	if (stopsBox.isSelected()) {
    		points = TripPoint.getTrip();
    	} else {
    		points = TripPoint.getMovingTrip();
    	}
    	
    	int seconds = Integer.parseInt((String) timeBox.getSelectedItem());
    	final long totalMillis = seconds * 1000L;
    	final long startTime = System.currentTimeMillis();
    	final Image image = new ImageIcon("raccoon.png").getImage();
    	System.out.println("Image width: " + image.getWidth(null));

    	drawn = 0;
    	raccoon = new IconMarker(toCoordinate(points.get(0)), 0.5, image);
    	mapViewer.addMapMarker(raccoon);
    	
    	timer = new Timer(10, new ActionListener() {
    		public void actionPerformed(ActionEvent e) {
    			long elapsed = System.currentTimeMillis() - startTime;
    			int target = (int) ((points.size() - 1) * elapsed / totalMillis);

    			if (target > points.size() - 1) {
    				target = points.size() - 1;
    			}

    			while (drawn < target) {
    				Coordinate from = toCoordinate(points.get(drawn));
    				Coordinate to = toCoordinate(points.get(drawn + 1));
    				MapPolygonImpl line = new MapPolygonImpl(from, to, to);
    				line.setColor(Color.RED);
    				mapViewer.addMapPolygon(line);
    				drawn++;
    			}

    			mapViewer.removeMapMarker(raccoon);
    			raccoon = new IconMarker(toCoordinate(points.get(drawn)), 0.5, image);
    			mapViewer.addMapMarker(raccoon);

    			if (drawn >= points.size() - 1) {
    				timer.stop();
    			}
    		}
    	});
    	timer.start();
    }

    private static Coordinate toCoordinate(TripPoint point) {
    	return new Coordinate(point.getLat(), point.getLon());
    }
    	
}