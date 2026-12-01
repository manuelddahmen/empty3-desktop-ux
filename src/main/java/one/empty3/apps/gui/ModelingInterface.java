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

package one.empty3.apps.gui;

import one.empty3.library.*;
import one.empty3.library.core.export.STLExport;
import one.empty3.library.core.nurbs.CourbeParametriquePolynomialeBezier;
import one.empty3.library.core.nurbs.FctXY;
import one.empty3.library.core.testing.jvm.Resolution;
import one.empty3.libs.Color;
import one.empty3.libs.Image;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

/*
 * @author Manuel Dahmen
 * cr 2021
 */
public class ModelingInterface extends JFrame {
    private static final int PAINT_POINT = 1;
    private static final int PAINT_RECT = 2;
    private static final int PAINT_GRAD = 4;
    private final int RES_Y = 2000;
    private final int RES_X = 2000;
    private one.empty3.apps.gui.Tubulaire4map tubulaire4;
    private Camera camera;
    private BufferedImage image;
    private Color paintColor = new Color(Color.WHITE);
    private int drawUtil = 2;
    private boolean runningViewDisplay = false;
    private java.awt.Point p1;
    private java.awt.Point p2;
    private Scene scene;
    private int pc;

    private JMenuBar menuBar3;
    private JSplitPane splitPane1;
    private JScrollPane scrollPane1;
    private JPanel panel2;
    private JMenuBar menuBar1;
    private JMenuItem menuItem16;
    private JMenuItem menuItem1;
    private JPanel panel3;
    private JScrollPane scrollPane2;
    private JPanel panel1;
    private JMenuBar menuBar2;
    private JMenuItem menuItem2;
    private JMenu menu1;
    private JMenuItem menuItem6;
    private JMenuItem menuItem5;
    private JMenu menu2;
    private JMenuItem menuItem10pc;
    private JMenuItem menuItem20pc;
    private JMenuItem menuItem30pc;
    private JMenuItem menuItem40pc;
    private JMenuItem menuItem50pc;
    private JMenuItem menuItem60pc;
    private JMenuItem menuItem7;
    private JMenuItem menuItem3;
    private JMenu menu3;
    private JMenuItem menuItem13;
    private JTextField textField1;
    private JMenuItem menuItem14;
    private JTextField textField2;
    private JMenuItem menuItem15;
    private JPanel panel4;
    private JLabel label1;


    public ModelingInterface() {
        initComponents();
        init();
    }

    public static void main(String[] args) {
        ModelingInterface modelingInterface = new ModelingInterface();
        modelingInterface.setVisible(true);
    }

    public void init() {

        image = new BufferedImage(RES_X, RES_Y, BufferedImage.TYPE_INT_RGB);
        tubulaire4 = new Tubulaire4map();
        tubulaire4.declareProperties();
        tubulaire4.getSoulCurve().setElem(new CourbeParametriquePolynomialeBezier());
        ((CourbeParametriquePolynomialeBezier) (tubulaire4.getSoulCurve().getElem())).getCoefficients().setElem(new Point3D(0.25, 0., 10.), 0);
        ((CourbeParametriquePolynomialeBezier) (tubulaire4.getSoulCurve().getElem())).getCoefficients().setElem(new Point3D(0., 0., 2.5), 1);
        ((CourbeParametriquePolynomialeBezier) (tubulaire4.getSoulCurve().getElem())).getCoefficients().setElem(new Point3D(0., 0., -2.5), 2);
        ((CourbeParametriquePolynomialeBezier) (tubulaire4.getSoulCurve().getElem())).getCoefficients().setElem(new Point3D(0., 0.25, -10.), 3);
        tubulaire4.getDiameterFunction().setElem(new FctXY());
        tubulaire4.getDiameterFunction().getElem().setFormulaX("20.0");
        try {
            tubulaire4.texture(new TextureImg(new Image(ImageIO.read(new File("sauvegardes/WIN_20210622_09_55_55_Pro.jpg")))));
        } catch (IOException e) {
            e.printStackTrace();
            tubulaire4.texture(new ColorTexture(Color.WHITE.getRGB()));
        }
        tubulaire4.setIncrU(0.01);
        tubulaire4.setIncrV(0.1);

        camera = new Camera(Point3D.Y.mult(80.), Point3D.O0, Point3D.Z);

        Graphics g = image.getGraphics();
        Color color = new Color(Lumiere.getIntFromFloats(0.5f, 0.0f, 0.0f));
        g.setColor(color);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());


        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    public void refresh() {
        if (!runningViewDisplay)
            new Thread(() -> {
                runningViewDisplay = true;
                long nanos = System.nanoTime();
                ZBufferImpl zBuffer = new ZBufferImpl(panel3.getWidth(), panel3.getHeight());
                zBuffer.setDisplayType(ZBufferImpl.SURFACE_DISPLAY_POINTS_DEEP);
                zBuffer.texture(new ColorTexture(Color.WHITE.getRGB()));
                zBuffer.backgroundTexture(new ColorTexture(Color.WHITE.getRGB()));
                scene = new Scene();
                tubulaire4.updateBufferedImage(image);
                scene.add(tubulaire4);
                scene.cameraActive(camera);
                zBuffer.scene(scene);
                zBuffer.camera(camera);
                zBuffer.idzpp();
                zBuffer.draw();
                Image ecBufferedImage = zBuffer.image2();
                Graphics graphics = panel3.getGraphics();
                graphics.drawImage(ecBufferedImage, 0, 0, panel3.getWidth(), panel3.getHeight(), null);
                graphics = panel4.getGraphics();
                graphics.drawImage(image, 0, 0, panel4.getWidth(), panel4.getHeight(), null);
                Logger.getAnonymousLogger().log(Level.INFO, "Nano time ellapsed: " + (System.nanoTime() - nanos) / 1000000000d);
                runningViewDisplay = false;
            }).start();
    }

    private void menuItemRefresh3DActionPerformed(ActionEvent e) {
        refresh();
    }

    private void menuItemUpdateViewActionPerformed(ActionEvent e) {
        refresh();
    }

    private void menuItemChooseColorActionPerformed(ActionEvent e) {
        JColorChooser colorChooser = new JColorChooser(paintColor);
        colorChooser.setVisible(true);
        if ((paintColor = new Color(JColorChooser.showDialog(this, "Choose paint color", paintColor))) != null) {
            menuItem3.setBackground(paintColor);
        }
    }

    private void menuItem3ActionPerformed(ActionEvent e) {
        refresh();
    }

    private void menuItemDrawRectangleActionPerformed(ActionEvent e) {
        drawUtil = PAINT_RECT;
    }

    private void panel4MouseDragged(MouseEvent e) {
    }

    private void draw(java.awt.Point p1, Point p2) {
        Graphics g = image.getGraphics();

        switch (drawUtil) {
            case PAINT_RECT:
                g.setColor(paintColor);
                g.fillRect((int) (p1.getX() / panel4.getWidth() * image.getWidth()),
                        (int) (p1.getY() / panel4.getHeight() * image.getHeight()),

                        (int) (p2.getX() / panel4.getWidth() * image.getWidth())
                                - (int) (p1.getX() / panel4.getWidth() * image.getWidth()),

                        (int) (p2.getY() / panel4.getHeight() * image.getHeight())
                                - (int) (p1.getY() / panel4.getHeight() * image.getHeight()));
                System.out.printf("Action: Rect drawn\n");
                break;
            case PAINT_GRAD:
                double s;
                if (p1.getX() > p2.getX()) {
                    s = p1.getX();
                    p1.setLocation(p2.getX(), p1.getY());
                    p2.setLocation(s, p1.getY());
                }
                if (p1.getY() > p2.getY()) {
                    s = p1.getY();
                    p1.setLocation(p1.getX(), p2.getY());
                    p2.setLocation(p1.getX(), s);
                }


                double[] doubles1 = Lumiere.getDoubles(paintColor.getRGB());
                for (double i = p1.getX(); i < p2.getX(); i++) {
                    for (double j = p1.getY(); j < p2.getY(); j++) {
                        int ix = (int) (i / panel4.getWidth() * image.getWidth());
                        int iy = (int) (j / panel4.getHeight() * image.getHeight());
                        double[] doubles = Lumiere.getDoubles(image.getRGB(ix, iy));

                        double k = pc / 100. * pc / 100.;
                        double k2 = 1.0;
                        double exp = Math.exp(-(ix * ix + iy * iy) * k);

                        for (int comp = 0; comp < doubles.length; comp++) {
                            double l = k2 * (doubles1[comp] - doubles[comp]);
                            doubles[comp] = doubles[comp] + l * exp;
                        }
                        int anInt = Lumiere.getInt(doubles);
                        image.setRGB(ix, iy, anInt);
                    }
                }
                System.out.printf("Action: Gradient drawn\n");

                break;
        }
        refresh();
    }

    private void panel4MousePressed(MouseEvent e) {
        p1 = e.getPoint();
    }

    private void panel4MouseClicked(MouseEvent e) {
        p1 = e.getPoint();
    }

    private void panel4MouseReleased(MouseEvent e) {
        p2 = e.getPoint();
        draw(p1, p2);
    }

    private void menuItemExportModelActionPerformed(ActionEvent e) {
        long nanos = System.nanoTime();
        File file = new File("sauvegardes/objet" + Math.random() + ".stl");
        try {
            STLExport.save(file, scene, false);
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
        try {
            ImageIO.write(image, "jpg", new File(file.getAbsolutePath() + ".jpg"));
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
        try {
            ImageIO.write(((TextureImg) tubulaire4.texture()).getImage(), "jpg",
                    new File(file.getAbsolutePath() + "_text.jpg"));
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
        ZBufferImpl zBuffer = new ZBufferImpl(Resolution.HD1080RESOLUTION.x(),
                Resolution.HD1080RESOLUTION.y());
        zBuffer.setDisplayType(ZBufferImpl.SURFACE_DISPLAY_POINTS_DEEP);
        zBuffer.texture(new ColorTexture(Color.WHITE.getRGB()));
        zBuffer.backgroundTexture(new ColorTexture(Color.WHITE.getRGB()));
        scene = new Scene();
        tubulaire4.updateBufferedImage(image);
        scene.add(tubulaire4);
        scene.cameraActive(camera);
        zBuffer.scene(scene);
        zBuffer.camera(camera);
        zBuffer.idzpp();
        zBuffer.draw();
        Image ecBufferedImage = zBuffer.image2();
        try {
            ImageIO.write(ecBufferedImage, "jpg", new File(file.getAbsolutePath() + "-renderedImage.jpg"));
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
        Logger.getAnonymousLogger().log(Level.INFO, "Nano time ellapsed (save): " + (System.nanoTime() - nanos) / 1000000000d);
    }

    private void menuItemGradPCActionPerformed(ActionEvent e) {
        pc = Integer.parseInt(((JMenuItem) e.getSource()).getText().substring(0, 2));
        drawUtil = PAINT_GRAD;
    }

    private void initComponents() {
        menuBar3 = new JMenuBar();
        splitPane1 = new JSplitPane();
        scrollPane1 = new JScrollPane();
        panel2 = new JPanel();
        menuBar1 = new JMenuBar();
        menuItem16 = new JMenuItem();
        menuItem1 = new JMenuItem();
        panel3 = new JPanel();
        scrollPane2 = new JScrollPane();
        panel1 = new JPanel();
        menuBar2 = new JMenuBar();
        menuItem2 = new JMenuItem();
        menu1 = new JMenu();
        menuItem6 = new JMenuItem();
        menuItem5 = new JMenuItem();
        menu2 = new JMenu();
        menuItem10pc = new JMenuItem();
        menuItem20pc = new JMenuItem();
        menuItem30pc = new JMenuItem();
        menuItem40pc = new JMenuItem();
        menuItem50pc = new JMenuItem();
        menuItem60pc = new JMenuItem();
        menuItem7 = new JMenuItem();
        menuItem3 = new JMenuItem();
        menu3 = new JMenu();
        menuItem13 = new JMenuItem();
        textField1 = new JTextField();
        menuItem14 = new JMenuItem();
        textField2 = new JTextField();
        menuItem15 = new JMenuItem();
        panel4 = new JPanel();
        label1 = new JLabel();

        //======== this ========
        Container contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout(4, 4));
        setJMenuBar(menuBar3);

        //======== splitPane1 ========
        {
            splitPane1.setResizeWeight(0.5);
            splitPane1.setOneTouchExpandable(true);

            //======== scrollPane1 ========
            {
                //======== panel2 ========
                {
                    panel2.setLayout(new BorderLayout());

                    //======== menuBar1 ========
                    {
                        //---- menuItem16 ----
                        menuItem16.addActionListener(e -> menuItemExportModelActionPerformed(e));
                        menuBar1.add(menuItem16);

                        //---- menuItem1 ----
                        menuItem1.addActionListener(e -> menuItemRefresh3DActionPerformed(e));
                        menuBar1.add(menuItem1);
                    }
                    panel2.add(menuBar1, BorderLayout.NORTH);

                    //======== panel3 ========
                    {
                        panel3.setLayout(new BorderLayout());
                        panel3.setPreferredSize(new Dimension(400, 400));
                    }
                    panel2.add(panel3, BorderLayout.CENTER);
                }
                scrollPane1.setViewportView(panel2);
            }
            splitPane1.setLeftComponent(scrollPane1);

            //======== scrollPane2 ========
            {
                //======== panel1 ========
                {
                    panel1.setLayout(new BorderLayout());

                    //======== menuBar2 ========
                    {
                        //---- menuItem2 ----
                        menuItem2.setHorizontalAlignment(SwingConstants.LEFT);
                        menuItem2.addActionListener(e -> menuItemUpdateViewActionPerformed(e));
                        menuBar2.add(menuItem2);

                        //======== menu1 ========
                        {
                            menu1.setHorizontalAlignment(SwingConstants.LEFT);

                            //---- menuItem6 ----
                            menu1.add(menuItem6);

                            //---- menuItem5 ----
                            menuItem5.addActionListener(e -> menuItemDrawRectangleActionPerformed(e));
                            menu1.add(menuItem5);

                            //======== menu2 ========
                            {
                                //---- menuItem10pc ----
                                menuItem10pc.setText("10%");
                                menuItem10pc.addActionListener(e -> menuItemGradPCActionPerformed(e));
                                menu2.add(menuItem10pc);

                                //---- menuItem20pc ----
                                menuItem20pc.setText("20%");
                                menuItem20pc.addActionListener(e -> menuItemGradPCActionPerformed(e));
                                menu2.add(menuItem20pc);

                                //---- menuItem30pc ----
                                menuItem30pc.setText("30%");
                                menuItem30pc.addActionListener(e -> menuItemGradPCActionPerformed(e));
                                menu2.add(menuItem30pc);

                                //---- menuItem40pc ----
                                menuItem40pc.setText("40%");
                                menuItem40pc.addActionListener(e -> menuItemGradPCActionPerformed(e));
                                menu2.add(menuItem40pc);

                                //---- menuItem50pc ----
                                menuItem50pc.setText("50%");
                                menuItem50pc.addActionListener(e -> menuItemGradPCActionPerformed(e));
                                menu2.add(menuItem50pc);

                                //---- menuItem60pc ----
                                menuItem60pc.setText("60pc");
                                menuItem60pc.addActionListener(e -> menuItemGradPCActionPerformed(e));
                                menu2.add(menuItem60pc);
                            }
                            menu1.add(menu2);

                            //---- menuItem7 ----
                            menu1.add(menuItem7);
                        }
                        menuBar2.add(menu1);

                        //---- menuItem3 ----
                        menuItem3.setHorizontalAlignment(SwingConstants.LEFT);
                        menuItem3.addActionListener(e -> {
                            menuItemChooseColorActionPerformed(e);
                            menuItem3ActionPerformed(e);
                        });
                        menuBar2.add(menuItem3);

                        //======== menu3 ========
                        {
                            menu3.setHorizontalAlignment(SwingConstants.LEFT);

                            //---- menuItem13 ----
                            menu3.add(menuItem13);

                            //---- textField1 ----
                            textField1.setText("40");
                            menu3.add(textField1);

                            //---- menuItem14 ----
                            menu3.add(menuItem14);

                            //---- textField2 ----
                            textField2.setText("20");
                            menu3.add(textField2);

                            //---- menuItem15 ----
                            menu3.add(menuItem15);
                        }
                        menuBar2.add(menu3);
                    }
                    panel1.add(menuBar2, BorderLayout.NORTH);

                    //======== panel4 ========
                    {
                        panel4.addMouseMotionListener(new MouseMotionAdapter() {
                            @Override
                            public void mouseDragged(MouseEvent e) {
                                panel4MouseDragged(e);
                            }
                        });
                        panel4.addMouseListener(new MouseAdapter() {
                            @Override
                            public void mouseClicked(MouseEvent e) {
                                panel4MouseClicked(e);
                            }

                            @Override
                            public void mousePressed(MouseEvent e) {
                                panel4MousePressed(e);
                            }

                            @Override
                            public void mouseReleased(MouseEvent e) {
                                panel4MouseReleased(e);
                                panel4MouseReleased(e);
                            }
                        });
                        panel4.setLayout(new BorderLayout());
                        panel4.setPreferredSize(new Dimension(400, 400));
                    }
                    panel1.add(panel4, BorderLayout.CENTER);
                }
                scrollPane2.setViewportView(panel1);
            }
            splitPane1.setRightComponent(scrollPane2);
        }
        contentPane.add(splitPane1, BorderLayout.CENTER);

        //---- label1 ----
        contentPane.add(label1, BorderLayout.SOUTH);

        initComponentsI18n();
        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle("one.empty3.apps.gui.gui");
        setTitle(GuiI18nSettings.getString(bundle, "ModelingInterface.this.title", "Modeling Interface"));
        menuItem16.setText(GuiI18nSettings.getString(bundle, "ModelingInterface.menuItem16.text", "Save model"));
        menuItem1.setText(GuiI18nSettings.getString(bundle, "ModelingInterface.menuItem1.text", "Refresh"));
        menuItem2.setText(GuiI18nSettings.getString(bundle, "ModelingInterface.menuItem2.text", "Update View"));
        menu1.setText(GuiI18nSettings.getString(bundle, "ModelingInterface.menu1.text", "Draw"));
        menuItem6.setText(GuiI18nSettings.getString(bundle, "ModelingInterface.menuItem6.text", "Line"));
        menuItem5.setText(GuiI18nSettings.getString(bundle, "ModelingInterface.menuItem5.text", "Rectangle"));
        menu2.setText(GuiI18nSettings.getString(bundle, "ModelingInterface.menu2.text", "Gradient"));
        menuItem7.setText(GuiI18nSettings.getString(bundle, "ModelingInterface.menuItem7.text", "Text"));
        menuItem3.setText(GuiI18nSettings.getString(bundle, "ModelingInterface.menuItem3.text", "Color"));
        menu3.setText(GuiI18nSettings.getString(bundle, "ModelingInterface.menu3.text", "Gradient"));
        menuItem13.setText(GuiI18nSettings.getString(bundle, "ModelingInterface.menuItem13.text", "Radius"));
        menuItem14.setText(GuiI18nSettings.getString(bundle, "ModelingInterface.menuItem14.text", "Intensity"));
        menuItem15.setText(GuiI18nSettings.getString(bundle, "ModelingInterface.menuItem15.text", "Apply"));
        label1.setText(GuiI18nSettings.getString(bundle, "ModelingInterface.label1.text", "text"));
    }
}
