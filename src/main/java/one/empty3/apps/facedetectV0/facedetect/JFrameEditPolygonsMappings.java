/*
 *
 *  *
 *  *  * Copyright (c) 2026. Manuel Daniel Dahmen
 *  *  *
 *  *  *
 *  *  *    Copyright 2026 Manuel Daniel Dahmen
 *  *  *
 *  *  *    Licensed under the Apache License, Version 2.0 (the "License");
 *  *  *    you may not use this file except in compliance with the License.
 *  *  *    You may obtain a copy of the License at
 *  *  *
 *  *  *        http://www.apache.org/licenses/LICENSE-2.0
 *  *  *
 *  *  *    Unless required by applicable law or agreed to in writing, software
 *  *  *    distributed under the License is distributed on an "AS IS" BASIS,
 *  *  *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  *  *    See the License for the specific language governing permissions and
 *  *  *    limitations under the License.
 *  *
 *  *
 *
 *
 *
 *  * Created by Manuel D Dahmen 2026
 *
 *
 */

package one.empty3.apps.facedetectV0.facedetect;

import one.empty3.apps.feature.app.replace.javax.imageio.ImageIO;
import one.empty3.apps.gui.GuiI18nSettings;
import one.empty3.library.Config;
import one.empty3.library.core.testing.jvm.Resolution;
import one.empty3.library.ZBufferFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.Dimension;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ResourceBundle;

/**
 * @author manue
 */
public class JFrameEditPolygonsMappings extends JFrame {
    private static final String BUNDLE_NAME = "one.empty3.library.core.testing.Bundle";
    private static final int EDIT_POINT_POSITION = 1;
    File lastDirectory;
    private Config config;
    Thread threadDisplay;
    private int mode = 0;
    private int SELECT_POINT;
    private BufferedImage currentHD;

    public JFrameEditPolygonsMappings() {
        initComponents();

        editPolygonsMappings2 = new EditPolygonsMappings(this);

        config = new Config();
        File fileDirectoryDefault = config.getDefaultFileOutput();
        if (fileDirectoryDefault == null)
            config.setDefaultFileOutput(new File("."));
        String lastDirectoryTmpStr = config.getMap().get("D3ModelFaceTexturing");
        if (lastDirectoryTmpStr == null) {
            lastDirectoryTmpStr = ".";
            config.getMap().put("D3ModelFaceTexturing", lastDirectoryTmpStr);
        }
        config.save();
        lastDirectory = new File(lastDirectoryTmpStr);
        if (!lastDirectory.exists())
            config.save();
        setContentPane(editPolygonsMappings2);
        pack();
        setVisible(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        threadDisplay = new Thread(editPolygonsMappings2);
        threadDisplay.start();
    }

    private void menuItemLoadImage(ActionEvent e) {
        JFileChooser loadImage = new JFileChooser();
        if (lastDirectory != null)
            loadImage.setCurrentDirectory(lastDirectory);
        if (loadImage.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            editPolygonsMappings2.loadImage(loadImage.getSelectedFile());
        }
        lastDirectory = loadImage.getCurrentDirectory();
    }

    private void menuItemAdd3DModel(ActionEvent e) {
        JFileChooser add3DModel = new JFileChooser();
        if (lastDirectory != null)
            add3DModel.setCurrentDirectory(lastDirectory);
        if (add3DModel.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
            editPolygonsMappings2.add3DModel(add3DModel.getSelectedFile());
        lastDirectory = add3DModel.getCurrentDirectory();
    }

    private void menuItemLoadTxt(ActionEvent e) {
        JFileChooser loadImagePoints = new JFileChooser();
        if (lastDirectory != null)
            loadImagePoints.setCurrentDirectory(lastDirectory);
        if (loadImagePoints.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
            editPolygonsMappings2.loadTxt(loadImagePoints.getSelectedFile());
        lastDirectory = loadImagePoints.getCurrentDirectory();
    }

    private void menuItemEditPointPosition(ActionEvent e) {
        editPolygonsMappings2.editPointPosition();
    }

    private void thisWindowClosing(WindowEvent e) {
        config.getMap().put("D3ModelFaceTexturing", lastDirectory.getAbsolutePath());
        config.save();
        try {
            editPolygonsMappings2.testHumanHeadTexturing.setMaxFrames(0);
            editPolygonsMappings2.isRunning = false;
            editPolygonsMappings2.testHumanHeadTexturing.stop();
            Thread.sleep(1000);
        } catch (InterruptedException | RuntimeException ex) {
            ex.printStackTrace();
        }
        super.dispose();
        System.exit(0);
    }

    private void menuItemSelectPoint(ActionEvent e) {
        mode = SELECT_POINT;
        editPolygonsMappings2.selectPointPosition();
    }

    private void panelModelViewMouseClicked(ActionEvent e) {
    }

    private void menuItemSaveModifiedVertex(ActionEvent e) {
        JFileChooser saveImageDeformed = new JFileChooser();
        if (lastDirectory != null)
            saveImageDeformed.setCurrentDirectory(lastDirectory);
        if (saveImageDeformed.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            editPolygonsMappings2.saveTxtOut(saveImageDeformed.getSelectedFile());
        }
        lastDirectory = saveImageDeformed.getCurrentDirectory();
    }

    private void menuItemLoadModifiedVertex(ActionEvent e) {
        JFileChooser loadImageDeformed = new JFileChooser();
        if (lastDirectory != null)
            loadImageDeformed.setCurrentDirectory(lastDirectory);
        if (loadImageDeformed.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            editPolygonsMappings2.loadTxtOut(loadImageDeformed.getSelectedFile());
        }
        lastDirectory = loadImageDeformed.getCurrentDirectory();
    }

    private void menuItemHD(ActionEvent e) {
        TestHumanHeadTexturing testHumanHeadTexturing = TestHumanHeadTexturing.startAll(editPolygonsMappings2, editPolygonsMappings2.image,
                editPolygonsMappings2.model);
        testHumanHeadTexturing.setZ(ZBufferFactory.instance(Resolution.HD1080RESOLUTION.x(),
                Resolution.HD1080RESOLUTION.y()));
        testHumanHeadTexturing.setMaxFrames(1);
        Thread thread = new Thread(testHumanHeadTexturing);
        thread.start();
        while (thread.isAlive()) {
            System.out.println("+HD+");
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ex) {
                ex.printStackTrace();
                return;
            }
        }
        currentHD = testHumanHeadTexturing.zBufferImage;
        if (currentHD != null) {
            JFileChooser jFileChooser = new JFileChooser(config.getDefaultFileOutput());
            if (jFileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = jFileChooser.getSelectedFile();
                if (selectedFile != null && !selectedFile.exists()) {
                    String absolutePath = selectedFile.getAbsolutePath();
                    String extension = absolutePath.substring(absolutePath.lastIndexOf("."), absolutePath.length());
                    ImageIO.write(currentHD, extension, selectedFile);
                }
            }
        }
    }

    private void menuItem4K(ActionEvent e) {
    }

    private void menuBar1FocusGained(FocusEvent e) {
        editPolygonsMappings2.notMenuOpen = false;
    }

    private void menuBar1FocusLost(FocusEvent e) {
        editPolygonsMappings2.notMenuOpen = true;
    }

    private void initComponents() {
        menuBar1 = new JMenuBar();
        menu2 = new JMenu();
        menuItem1 = new JMenuItem();
        menuItem3 = new JMenuItem();
        menuItem8 = new JMenuItem();
        menuItem9 = new JMenuItem();
        menuItem2 = new JMenuItem();
        menuItem4 = new JMenuItem();
        menu1 = new JMenu();
        menuItemMoveLinesUp = new JMenuItem();
        menuItemMoveLinesDown = new JMenuItem();
        menuItemMoveLinesLeft = new JMenuItem();
        menuItemMoveColumnsRight = new JMenuItem();
        menuItemMoveRectangle = new JMenuItem();
        menuItem5 = new JMenuItem();
        menuItem6 = new JMenuItem();
        menuItem7 = new JMenuItem();
        menu4 = new JMenu();
        menuItem10 = new JMenuItem();
        menuItem11 = new JMenuItem();
        editPolygonsMappings2 = new EditPolygonsMappings();
        menu3 = new JMenu();

        setMinimumSize(new Dimension(830, 600));
        setMaximizedBounds(null);
        setIconImage(new ImageIcon("D:\\Current\\empty3-library-generic\\mite.png").getImage());
        setFocusTraversalPolicyProvider(true);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                thisWindowClosing(e);
            }
        });
        var contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());

        menuBar1.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                menuBar1FocusGained(e);
            }
            @Override
            public void focusLost(FocusEvent e) {
                menuBar1FocusLost(e);
            }
        });

        menuItem1.addActionListener(this::menuItemLoadImage);
        menu2.add(menuItem1);
        menuItem3.addActionListener(this::menuItemLoadTxt);
        menu2.add(menuItem3);
        menuItem8.addActionListener(this::menuItemSaveModifiedVertex);
        menu2.add(menuItem8);
        menuItem9.addActionListener(this::menuItemLoadModifiedVertex);
        menu2.add(menuItem9);
        menu2.add(menuItem2);
        menuItem4.addActionListener(this::menuItemAdd3DModel);
        menu2.add(menuItem4);
        menuBar1.add(menu2);

        menu1.add(menuItemMoveLinesUp);
        menu1.add(menuItemMoveLinesDown);
        menu1.add(menuItemMoveLinesLeft);
        menu1.add(menuItemMoveColumnsRight);
        menu1.add(menuItemMoveRectangle);
        menu1.add(menuItem5);
        menuItem6.setFocusable(true);
        menuItem6.setFocusCycleRoot(true);
        menuItem6.setFocusPainted(true);
        menuItem6.setFocusTraversalPolicyProvider(true);
        menuItem6.addActionListener(e -> {
            menuItemSelectPoint(e);
            panelModelViewMouseClicked(e);
        });
        menu1.add(menuItem6);
        menu1.add(menuItem7);
        menuBar1.add(menu1);

        menuItem10.addActionListener(this::menuItemHD);
        menu4.add(menuItem10);
        menuItem11.addActionListener(this::menuItem4K);
        menu4.add(menuItem11);
        menuBar1.add(menu4);

        setJMenuBar(menuBar1);

        editPolygonsMappings2.setMinimumSize(new Dimension(800, 600));
        contentPane.add(editPolygonsMappings2, BorderLayout.CENTER);

        menu3.setVisible(false);

        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);
        initComponentsI18n();

        setLocationRelativeTo(getOwner());
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        setTitle(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.this.title", "mapping texture form"));
        menu2.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menu2.text", "Files"));
        menuItem1.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem1.text", "Charge image"));
        menuItem3.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem3.text", "Load results from Face Detector (txt) (LEFT)"));
        menuItem8.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem8.text", "Save modified vertex in model (RIGHT)"));
        menuItem9.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem9.text", "Edit position/camera"));
        menuItem2.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem2.text", "42"));
        menuItem4.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem4.text", "Add 3D model"));

        menu1.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menu1.text", "Texture Edit"));
        menuItemMoveLinesUp.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemMoveLinesUp.text", "Move lines up"));
        menuItemMoveLinesDown.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemMoveLinesDown.text", "Remove point"));
        menuItemMoveLinesLeft.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemMoveLinesLeft.text", "Move columns left"));
        menuItemMoveColumnsRight.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemMoveColumnsRight.text", "Move columns right"));
        menuItemMoveRectangle.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemMoveRectangle.text", "Move Polygon"));
        menuItem5.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem5.text", "Select Vertex"));
        menuItem6.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem6.text", "Select Point"));
        menuItem7.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem7.text", "Unselect"));

        menu4.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menu4.text", "Render"));
        menuItem10.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem10.text", "HD"));
        menuItem11.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem11.text", "4K"));
        menu3.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menu3.text", "Edit"));
    }

    private JMenuBar menuBar1;
    private JMenu menu2;
    private JMenuItem menuItem1;
    private JMenuItem menuItem3;
    private JMenuItem menuItem8;
    private JMenuItem menuItem9;
    private JMenuItem menuItem2;
    private JMenuItem menuItem4;
    private JMenu menu1;
    private JMenuItem menuItemMoveLinesUp;
    private JMenuItem menuItemMoveLinesDown;
    private JMenuItem menuItemMoveLinesLeft;
    private JMenuItem menuItemMoveColumnsRight;
    private JMenuItem menuItemMoveRectangle;
    private JMenuItem menuItem5;
    private JMenuItem menuItem6;
    private JMenuItem menuItem7;
    private JMenu menu4;
    private JMenuItem menuItem10;
    private JMenuItem menuItem11;
    private EditPolygonsMappings editPolygonsMappings2;
    private JMenu menu3;

    public static void main(String[] args) {
        JFrameEditPolygonsMappings jFrameEditPolygonsMappings = new JFrameEditPolygonsMappings();
    }

    @Override
    public void dispose() {
        super.dispose();
        System.exit(0);
    }
}
