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

package one.empty3.apps.facedetect;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.vision.v1.VisionScopes;
import one.empty3.apps.facedetect.gcp.DistanceProxLinear44;
import one.empty3.apps.facedetect.vecmesh.Rotate;
import one.empty3.apps.facedetect.vecmesh.VecMeshEditor;
import one.empty3.apps.gui.GuiI18nSettings;
import one.empty3.library.Config;
import one.empty3.library.Point3D;
import one.empty3.library.Scene;
import one.empty3.library.core.testing.jvm.Resolution;
import one.empty3.library.objloader.E3Model;
import one.empty3.libs.Color;
import one.empty3.libs.Image;
import org.jetbrains.annotations.NotNull;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.*;
import java.util.List;
import java.util.logging.Filter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * @author manue
 */
public class JFrameEditPolygonsMappings extends JFrame {
    private static final String BUNDLE_NAME = "one.empty3.apps.facedetect.Bundle";
    EditPolygonsMappings editPolygonsMappings2;
    private static final String CREDENTIALS_FILE_PATH = "/resources/credentials.json";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final List<String> SCOPES = Collections.singletonList(VisionScopes.CLOUD_VISION);
    private static final String TOKENS_DIRECTORY_PATH = "tokens";
    private Credential credential;


    public double computeTimeMax;
    private Rotate rotate;
    private Thread threadPaint;


    public void validateCameraPosition(VecMeshEditor model) {
        if (model != null) {
            rotate = model.rotate;
        }
        if (rotate == null)
            return;
        editPolygonsMappings2.model.setVectX(rotate.getRotationMatrix().mult(editPolygonsMappings2.model.getVectX()));
        editPolygonsMappings2.model.setVectY(rotate.getRotationMatrix().mult(editPolygonsMappings2.model.getVectY()));
        editPolygonsMappings2.model.setVectZ(rotate.getRotationMatrix().mult(editPolygonsMappings2.model.getVectZ()));
    }

    public void setComputeMaxTime(double value) {
        this.computeTimeMax = value * 1000d;
        editPolygonsMappings2.setComputeMaxTime(computeTimeMax);
        if (editPolygonsMappings2.iTextureMorphMove != null)
            if (editPolygonsMappings2.iTextureMorphMove.distanceAB instanceof DistanceProxLinear43 d)
                d.setComputeMaxTime(computeTimeMax);
        if (editPolygonsMappings2.iTextureMorphMove.distanceAB instanceof DistanceProxLinear44_2 d)
            d.setComputeMaxTime(computeTimeMax);
    }

    public double getComputeTimeMax() {
        return computeTimeMax / 1000d;
    }

    public class MyFilter implements Filter {
        public boolean isLoggable(LogRecord record) {
            return record.getLevel().intValue() >= Level.SEVERE.intValue();
        }
    }

    File lastDirectory;
    private final Config config;
    Thread threadDisplay;
    private int mode = 0;
    private final int SELECT_POINT = 1;
    private Resolution resolutionOut;

    public JFrameEditPolygonsMappings() {

        initComponents();

        editPolygonsMappings2 = new EditPolygonsMappings(this);

        config = new Config();
        File fileDirectoryDefault = config.getDefaultFileOutput();
        if (fileDirectoryDefault == null)
            config.setDefaultFileOutput(new File("."));
        String lastDirectoryTmpStr = config.getMap().computeIfAbsent("D3ModelFaceTexturing", k -> ".");
        config.save();
        lastDirectory = new File(lastDirectoryTmpStr);
        config.getMap().putIfAbsent("D3ModelFaceTexturing", lastDirectory.getAbsolutePath());
        config.save();
        setContentPane(editPolygonsMappings2);
        pack();
        setVisible(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initParameters();
        threadDisplay = new Thread(editPolygonsMappings2);
        threadDisplay.start();

        Filter filter = new MyFilter();

        Logger.getAnonymousLogger().setFilter(filter);

    }

    public void initParameters() {
        if (editPolygonsMappings2 != null) {
            editPolygonsMappings2.opt1 = false;
            editPolygonsMappings2.hasChangedAorB = true;
            editPolygonsMappings2.distanceABClass = DistanceProxLinear2.class;
            //editPolygonsMappings2.iTextureMorphMoveImage = new TextureMorphMove();
            editPolygonsMappings2.optimizeGrid = false;
            editPolygonsMappings2.typeShape = DistanceAB.TYPE_SHAPE_QUADR;
        }

    }

    private void menuItemLoadImage(ActionEvent e) {
        JFileChooser loadImage = new JFileChooser();
        if (lastDirectory != null)
            loadImage.setCurrentDirectory(lastDirectory);
        int ret = loadImage.showOpenDialog(this);
        if (ret == JFileChooser.APPROVE_OPTION) {
            editPolygonsMappings2.loadImage(loadImage.getSelectedFile());
            lastDirectory = loadImage.getCurrentDirectory();
        } else if (ret == JFileChooser.ERROR_OPTION) {
            //System.exit(-1);
        }
    }

    private void loadImageRight(ActionEvent e) {
        JFileChooser loadImage = new JFileChooser();
        if (lastDirectory != null)
            loadImage.setCurrentDirectory(lastDirectory);
        Integer ret = loadImage.showOpenDialog(this);
        if (ret != null) {
            if (ret == JFileChooser.APPROVE_OPTION) {
                editPolygonsMappings2.loadImageRight(loadImage.getSelectedFile());
                lastDirectory = loadImage.getCurrentDirectory();
            } else if (ret == JFileChooser.ERROR_OPTION) {
                //System.exit(-1);
            }
        }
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
            if (TestHumanHeadTexturing.threadTest != null) {
                editPolygonsMappings2.testHumanHeadTexturing.stop(); // TestObjetUx stop method
                TestHumanHeadTexturing.threadTest.join(); // join thread as it's dying
            }
            Thread.sleep(1000);
        } catch (InterruptedException | RuntimeException ex) {
            ex.printStackTrace();
        }
        super.dispose();
        //System.exit(0);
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
            editPolygonsMappings2.saveTxtOutRightMddel(saveImageDeformed.getSelectedFile());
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

    public class SaveTexture {
        private final Resolution resolution;
        private final E3Model model;
        private BufferedImage image;

        public SaveTexture(@NotNull Resolution resolution, @NotNull BufferedImage image, @NotNull E3Model model, BufferedImage imageFileRight) {
            this.resolution = resolution;
            this.model = model;
            this.image = image;

        }

        public BufferedImage computeTexture() {
            final BufferedImage image = editPolygonsMappings2.image;
            TextureMorphMove iTextureMorphMoveImage = new TextureMorphMove(editPolygonsMappings2, editPolygonsMappings2.distanceABClass);
            BufferedImage imageOut = new BufferedImage(resolution.x(), resolution.y(), BufferedImage.TYPE_INT_RGB);
            model.texture(iTextureMorphMoveImage);
            for (double u = 0; u < 1.0; u += 1.0 / image.getWidth()) {
                for (double v = 0; v < 1.0; v += 1.0 / image.getHeight()) {
                    int colorAt1 = editPolygonsMappings2.iTextureMorphMove.getColorAt(u, v);
                    imageOut.setRGB((int) Math.min(editPolygonsMappings2.image.getWidth() - 1, u * editPolygonsMappings2.image.getHeight()),
                            (int) Math.min(editPolygonsMappings2.image.getHeight() - 1, v * editPolygonsMappings2.image.getHeight()), colorAt1);
                }
                Logger.getAnonymousLogger().log(Level.INFO, "Image column #" + ((int) (u * 100)) + "% : done");
            }
            return imageOut;
        }
    }

    private void menuItemHD(ActionEvent e, Resolution resolutionOut) {
        resolutionOut = Resolution.HD1080RESOLUTION;
        final Resolution resolutionOutFinal = resolutionOut;
        Runnable jpg = () -> {
            if (editPolygonsMappings2.image == null || editPolygonsMappings2.pointsInImage == null || editPolygonsMappings2.pointsInModel == null
                    || editPolygonsMappings2.model == null) {
                return;
            }
            TextureMorphMove textureMorphMoveImage = new TextureMorphMove(editPolygonsMappings2, DistanceProxLinear1.class);
            textureMorphMoveImage.distanceAB = new DistanceProxLinear44_2(editPolygonsMappings2.pointsInImage.values().stream().toList(),
                    editPolygonsMappings2.pointsInModel.values().stream().toList(),
                    editPolygonsMappings2.points3.values().stream().toList(),
                    new Dimension(editPolygonsMappings2.image.getWidth(), editPolygonsMappings2.image.getHeight()),
                    new Dimension(Resolution.HD1080RESOLUTION.x(), Resolution.HD1080RESOLUTION.y()),
                    new Dimension(editPolygonsMappings2.imageFileRight.getWidth(), editPolygonsMappings2.imageFileRight.getHeight()),
                    true, true, new Image(editPolygonsMappings2.imageFileRight));

            TestHumanHeadTexturing t = TestHumanHeadTexturing.startAll(editPolygonsMappings2, editPolygonsMappings2.image, editPolygonsMappings2.imageFileRight,
                    (E3Model) editPolygonsMappings2.model, one.empty3.apps.testobject.Resolution.HD1080RESOLUTION );


            File file = new File(config.getDefaultFileOutput()
                    + File.separator + "output-face-on-model-texture" + UUID.randomUUID() + ".jpg");
                BufferedImage bi = null;
                while(t.zBufferImage()==null) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ex) {
                        Logger.getAnonymousLogger().severe("Cannot save/read" + ex.getMessage());
                    }
                }
            try {
                ImageIO.write(t.zBufferImage(), "jpg", file);
            } catch (IOException ex) {
                ex.printStackTrace();
            }

            if (resolutionOutFinal.equals(Resolution.HD1080RESOLUTION))
                Logger.getAnonymousLogger().log(Level.INFO, "Smart generated HD image");
            else
                Logger.getAnonymousLogger().log(Level.INFO, "Smart generated 4K image");
            Logger.getAnonymousLogger().log(Level.INFO, file.getAbsolutePath());
        };
        Thread thread = new Thread(jpg);
        thread.start();
    }

    private void menuItem4K(ActionEvent e) {
        this.resolutionOut = Resolution.K4RESOLUTION;
        menuItemHD(e, resolutionOut);
    }


    private void menuBar1FocusLost(FocusEvent e) {
        editPolygonsMappings2.notMenuOpen = true;
    }

    private void checkBoxMenuItemShapeTypePolygons(ActionEvent e) {
        if (e.getSource() instanceof JCheckBoxMenuItem r) {
            if (r.isSelected()) {
                editPolygonsMappings2.iTextureMorphMove.distanceAB.typeShape = DistanceAB.TYPE_SHAPE_QUADR;
                editPolygonsMappings2.typeShape = DistanceAB.TYPE_SHAPE_QUADR;
            }
        }
        editPolygonsMappings2.hasChangedAorB = true;
    }

    private void checkBoxMenuItemTypeShapeBezier(ActionEvent e) {
        if (e.getSource() instanceof JCheckBoxMenuItem r) {
            if (r.isSelected()) {
                editPolygonsMappings2.iTextureMorphMove.distanceAB.typeShape = DistanceAB.TYPE_SHAPE_BEZIER;
                editPolygonsMappings2.typeShape = DistanceAB.TYPE_SHAPE_BEZIER;
            }
        }
        editPolygonsMappings2.hasChangedAorB = true;
    }

    private void checkBoxMenuItem1(ActionEvent e) {
        if (e.getSource() instanceof JCheckBoxMenuItem r) {
            if (r.isSelected()) {
                editPolygonsMappings2.iTextureMorphMove.distanceAB.opt1 = true;
                editPolygonsMappings2.opt1 = true;
            } else {
                editPolygonsMappings2.iTextureMorphMove.distanceAB.opt1 = true;
                editPolygonsMappings2.opt1 = true;
            }
        }
        editPolygonsMappings2.hasChangedAorB = true;
    }

    private void menuItemClassBezier2(ActionEvent e) {
        //editPolygonsMappings2.iTextureMorphMove.setDistanceABclass(DistanceBezier3.class);
        editPolygonsMappings2.distanceABClass = DistanceBezier3.class;
        editPolygonsMappings2.hasChangedAorB = true;
    }

    private void menuItem1DistanceBB(ActionEvent e) {
        ///editPolygonsMappings2.iTextureMorphMove.setDistanceABclass(DistanceBB.class);
        editPolygonsMappings2.distanceABClass = DistanceBB.class;
        editPolygonsMappings2.hasChangedAorB = true;
    }

    private void menuItemLinearProx1(ActionEvent e) {
        //editPolygonsMappings2.iTextureMorphMove.setDistanceABclass(DistanceProxLinear1.class);
        editPolygonsMappings2.distanceABClass = DistanceProxLinear1.class;
        editPolygonsMappings2.hasChangedAorB = true;
    }

    private void menuItemLinearProx2(ActionEvent e) {
        //editPolygonsMappings2.iTextureMorphMove.setDistanceABclass(DistanceProxLinear2.class);
        editPolygonsMappings2.distanceABClass = DistanceProxLinear2.class;
        editPolygonsMappings2.hasChangedAorB = true;
    }

    private void menuItemLinearProx3(ActionEvent e) {
        //editPolygonsMappings2.iTextureMorphMove.setDistanceABclass(DistanceProxLinear3.class);
        editPolygonsMappings2.distanceABClass = DistanceProxLinear3.class;
        editPolygonsMappings2.hasChangedAorB = true;
    }

    private void distanceLinear4(ActionEvent e) {
        //editPolygonsMappings2.iTextureMorphMove.setDistanceABclass(DistanceProxLinear3.class);
        editPolygonsMappings2.distanceABClass = DistanceProxLinear4.class;
        //editPolygonsMappings2.hasChangedAorB = true;
    }

    private void menuItem4Plus(ActionEvent e) {
        try {
            String name = ((JMenuItem) (e.getSource())).getText();
            if (name.equals("44")) name = "44_2";//!!!!!!!!!!!!!!!!
            Class<?> aClass = Class.forName("one.empty3.apps.facedetect.DistanceProxLinear" + name);
            editPolygonsMappings2.distanceABClass = (Class<? extends DistanceAB>) aClass;
            editPolygonsMappings2.hasChangedAorB = true;

        } catch (ClassNotFoundException | ClassCastException ex) {
            ex.printStackTrace();
        }
    }

    private void optimizeGrid(ActionEvent e) {
        if (e.getSource() instanceof JCheckBoxMenuItem r) {

            editPolygonsMappings2.iTextureMorphMove.distanceAB.optimizeGrid = (r.isSelected());
        }
        editPolygonsMappings2.hasChangedAorB = true;
    }

    private void menuBar1MouseEnteredMenu(MouseEvent e) {
        editPolygonsMappings2.notMenuOpen = false;
    }

    private void menuBar1MouseExited(MouseEvent e) {
        editPolygonsMappings2.notMenuOpen = true;

    }

    private void menuItemSaveLandmarksRight(ActionEvent e) {
        JFileChooser saveImageDeformed = new JFileChooser();
        if (lastDirectory != null)
            saveImageDeformed.setCurrentDirectory(lastDirectory);
        if (saveImageDeformed.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            editPolygonsMappings2.saveTxtOutRightMddel(saveImageDeformed.getSelectedFile());
        }
        lastDirectory = saveImageDeformed.getCurrentDirectory();
    }

    private void menuItemLandmarksLeft(ActionEvent e) {
        JFileChooser saveImageDeformed = new JFileChooser();
        if (lastDirectory != null)
            saveImageDeformed.setCurrentDirectory(lastDirectory);
        if (saveImageDeformed.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            editPolygonsMappings2.saveTxtOutLeftPicture(saveImageDeformed.getSelectedFile());
        }
        lastDirectory = saveImageDeformed.getCurrentDirectory();
    }

    private void menuItem8(ActionEvent e) {
        // TODO add your code here
    }

    private void menuItem13(ActionEvent e) {
        editPolygonsMappings2.distanceABClass = DistanceProxLinear43.class;
        editPolygonsMappings2.hasChangedAorB = true;

    }

    private void menuItem44(ActionEvent e) {
        editPolygonsMappings2.distanceABClass = DistanceProxLinear44_2.class;
        editPolygonsMappings2.hasChangedAorB = true;

    }

    private void editPolygonsMappings2MouseDragged(MouseEvent e) {
        // TODO add your code here
    }

    private void checkBoxMenuItemPoly(ActionEvent e) {
        // TODO add your code here
    }

    private void checkBoxMenuItemBezier(ActionEvent e) {
        // TODO add your code here
    }

    private void addPoint(ActionEvent e) {
        if (editPolygonsMappings2.pointsInImage != null && editPolygonsMappings2.pointsInModel != null) {
            UUID num = UUID.randomUUID();
            editPolygonsMappings2.pointsInImage.put("LANDMARK_" + num, Point3D.O0);
            editPolygonsMappings2.pointsInModel.put("LANDMARK_" + num, Point3D.O0);
        } else {
            Logger.getAnonymousLogger().log(Level.WARNING, "Map of points image/model is null");
        }
    }

    private void loadTxtOut(ActionEvent e) {
        JFileChooser loadImageDeformed = new JFileChooser();
        if (lastDirectory != null)
            loadImageDeformed.setCurrentDirectory(lastDirectory);
        if (loadImageDeformed.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            editPolygonsMappings2.loadTxtOut(loadImageDeformed.getSelectedFile());
        }
        lastDirectory = loadImageDeformed.getCurrentDirectory();

    }

    private void stopRenderer(ActionEvent e) {
        editPolygonsMappings2.stopRenderer();
    }

    private void startRenderer(ActionEvent e) {
        try {
            threadPaint = new Thread() {
                public void run() {
                    editPolygonsMappings2.iTextureMorphMove = new

                            TextureMorphMove(editPolygonsMappings2, editPolygonsMappings2.distanceABClass);

                    if (editPolygonsMappings2.pointsInImage.size() >= 3 && editPolygonsMappings2.pointsInModel.size() >= 3) {
                    }

                    editPolygonsMappings2.threadDistanceIsNotRunning = true;
                    editPolygonsMappings2.hasChangedAorB = true;
                    editPolygonsMappings2.renderingStarted = true;
                }
            };
            threadPaint.start();
        } catch (RuntimeException ex) {
            ex.printStackTrace();
        }
    }

    private void photoPlaneRepresentable(ActionEvent e) {
    }

    private void addPlane(ActionEvent e) {
        editPolygonsMappings2.add3DModelFillPanel(new File("resources/models/plane blender2.obj"));
    }

    private void menuItemDistBezier2(ActionEvent e) {
        // TODO add your code here
    }

    /***
     * Starts rendering loop
     * @param e
     */
    private void renderVideo(ActionEvent e) {
        Thread videoCreationThread = new Thread(() -> {
            System.out.println("Video creation stub start");
            File[] imagesIn = null;
            File[] txtIn = null;
            File[] txtout = null;
            E3Model model;
            editPolygonsMappings2.durationMilliS = 30000;
            if (editPolygonsMappings2.inImageType == EditPolygonsMappings.MULTIPLE) {
                if (editPolygonsMappings2.imagesDirectory.isDirectory()) {
                    imagesIn = new File[editPolygonsMappings2.imagesDirectory.listFiles().length];
                    Object[] array = Arrays.stream(editPolygonsMappings2.imagesDirectory.listFiles()).sequential().filter(file -> file.getAbsolutePath().substring(-4).toLowerCase().equals(".jpg") || file.getAbsolutePath().substring(-4).toLowerCase().equals(".png")).toArray();
                    for (int i = 0; i < array.length; i++) {
                        imagesIn[i] = (File) array[i];
                    }
                }
            }
            if (editPolygonsMappings2.inTxtType == EditPolygonsMappings.MULTIPLE) {
                if (editPolygonsMappings2.txtInDirectory.isDirectory()) {
                    txtIn = new File[editPolygonsMappings2.txtInDirectory.listFiles().length];
                    Object[] array = Arrays.stream(editPolygonsMappings2.txtInDirectory.listFiles()).sequential().filter(file -> file.getAbsolutePath().substring(-4).toLowerCase().equals(".txt")).toArray();
                    for (int i = 0; i < array.length; i++) {
                        txtIn[i] = (File) array[i];
                    }
                }
            }
            if (editPolygonsMappings2.outTxtType == EditPolygonsMappings.MULTIPLE) {
                if (editPolygonsMappings2.txtOutDirectory.isDirectory()) {
                    txtout = new File[editPolygonsMappings2.txtOutDirectory.listFiles().length];
                    Object[] array = Arrays.stream(editPolygonsMappings2.txtInDirectory.listFiles()).sequential().filter(file -> file.getAbsolutePath().substring(-4).toLowerCase().equals(".txt")).toArray();
                    for (int i = 0; i < array.length; i++) {
                        txtout[i] = (File) array[i];
                    }
                }
            }
            if (editPolygonsMappings2.model != null) {
                model = editPolygonsMappings2.model;
            }

            BufferedImage currentZbufferImage = editPolygonsMappings2.testHumanHeadTexturing.zBufferImage();
            if (editPolygonsMappings2.inImageType == EditPolygonsMappings.MULTIPLE
                    && editPolygonsMappings2.inTxtType == EditPolygonsMappings.MULTIPLE
                    && editPolygonsMappings2.outTxtType == EditPolygonsMappings.SINGLE) {
                for (int j = 0; j < imagesIn.length; j++) {
                    File ii = imagesIn[j];
                    File ti = txtIn[j];
                    File to = txtout[j];
                    editPolygonsMappings2.loadImage(ii);
                    editPolygonsMappings2.loadTxt(ti);
                    editPolygonsMappings2.loadImage(to);

                    startRenderer(null);

                    while (editPolygonsMappings2.testHumanHeadTexturing.zBufferImage() == currentZbufferImage && j < imagesIn.length) {


                        try {
                            Thread.sleep(199);
                        } catch (InterruptedException ex) {
                            Logger.getAnonymousLogger().severe("Cannot save/read" + ex.getMessage());
                        }
                        currentZbufferImage = editPolygonsMappings2.testHumanHeadTexturing.zBufferImage();
                    }

                    try {
                        ImageIO.write(currentZbufferImage, "xjpg", new File(config.getDefaultFileOutput() + File.separator + String.format("FRAME%d.jpg", j)));
                    } catch (IOException ex) {
                        Logger.getAnonymousLogger().severe("Cannot save/read" + ex.getMessage());
                    }

                }
            }
        });
        videoCreationThread.start();
    }

    private void loadMovieIn(ActionEvent e) {
        JFileChooser loadImageDeformed = new JFileChooser();
        loadImageDeformed.setDialogType(JFileChooser.DIRECTORIES_ONLY);
        if (lastDirectory != null)
            loadImageDeformed.setCurrentDirectory(lastDirectory);
        if (loadImageDeformed.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            editPolygonsMappings2.loadImages(loadImageDeformed.getSelectedFile());
        }
        lastDirectory = loadImageDeformed.getCurrentDirectory();
    }

    private void loadResultsFromVideoLeft(ActionEvent e) {
        JFileChooser loadImageDeformed = new JFileChooser();
        loadImageDeformed.setDialogType(JFileChooser.DIRECTORIES_ONLY);
        if (lastDirectory != null)
            loadImageDeformed.setCurrentDirectory(lastDirectory);
        if (loadImageDeformed.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            editPolygonsMappings2.loadTxtVideoDirectory(loadImageDeformed.getSelectedFile());
        }
        lastDirectory = loadImageDeformed.getCurrentDirectory();
    }

    private void loadResultsFromVideoRight(ActionEvent e) {
        JFileChooser loadImageDeformed = new JFileChooser();
        if (lastDirectory != null)
            loadImageDeformed.setCurrentDirectory(lastDirectory);
        if (loadImageDeformed.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            editPolygonsMappings2.loadTxtOutVideoDirectory(loadImageDeformed.getSelectedFile());
        }
        lastDirectory = loadImageDeformed.getCurrentDirectory();
    }

    private void chargeVideoDirectory(ActionEvent e) {
        JFileChooser loadImageDeformed = new JFileChooser();
        if (lastDirectory != null)
            loadImageDeformed.setCurrentDirectory(lastDirectory);
        if (loadImageDeformed.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            editPolygonsMappings2.imagesDirectory = loadImageDeformed.getSelectedFile();
        }
        lastDirectory = loadImageDeformed.getCurrentDirectory();
    }

    private void loginWithGoogle(ActionEvent e) {
        try {
            credential = getCredentials();
            JOptionPane.showMessageDialog(this, "Login successful!");
        } catch (IOException | GeneralSecurityException ex) {
            Logger.getLogger(JFrameEditPolygonsMappings.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Login failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Credential getCredentials() throws IOException, GeneralSecurityException {
        try (InputStream credentialsStream =
                     JFrameEditPolygonsMappings.class.getResourceAsStream(CREDENTIALS_FILE_PATH)) {
            if (credentialsStream == null) {
                throw new FileNotFoundException("Resource not found: " + CREDENTIALS_FILE_PATH);
            }

            try (InputStreamReader reader =
                         new InputStreamReader(credentialsStream, StandardCharsets.UTF_8)) {
                GoogleClientSecrets clientSecrets =
                        GoogleClientSecrets.load(JSON_FACTORY, reader);

                final NetHttpTransport httpTransport =
                        GoogleNetHttpTransport.newTrustedTransport();
                File tokensDirectory = new File(TOKENS_DIRECTORY_PATH);

                GoogleAuthorizationCodeFlow authorizationFlow =
                        new GoogleAuthorizationCodeFlow.Builder(
                                httpTransport,
                                JSON_FACTORY,
                                clientSecrets,
                                SCOPES
                        )
                                .setDataStoreFactory(new FileDataStoreFactory(tokensDirectory))
                                .setAccessType("offline")
                                .build();

                final int localServerPort = 8888;
                LocalServerReceiver localServerReceiver =
                        new LocalServerReceiver.Builder()
                                .setPort(localServerPort)
                                .build();

                return new AuthorizationCodeInstalledApp(authorizationFlow, localServerReceiver)
                        .authorize("user");
            }
        }
    }

    private void faceDetector(ActionEvent e) {


        try {
            String s1 = new LoadTxtFromImage().loadText(editPolygonsMappings2.image);
            String s = editPolygonsMappings2.imageFile.getAbsolutePath() + ".txt";
            File file = new File(s);
            PrintWriter printWriter = new PrintWriter(file);
            printWriter.println(s1);
            printWriter.flush();
            printWriter.close();
            editPolygonsMappings2.loadTxt(new File(s));
        } catch (IOException ex) {
            Logger.getAnonymousLogger().severe("Cannot save/read" + ex.getMessage());
        }
    }


    private void menuItemHDTextures(ActionEvent e) {
        editPolygonsMappings2.hdTextures = ((JCheckBoxMenuItem) (e.getSource())).isSelected();

        if (editPolygonsMappings2.hdTextures) {
            TestHumanHeadTexturing.startAll(editPolygonsMappings2, editPolygonsMappings2.image,
                    editPolygonsMappings2.imageFileRight, editPolygonsMappings2.model, one.empty3.apps.testobject.Resolution.HD1080RESOLUTION);
        } else {
            TestHumanHeadTexturing.startAll(editPolygonsMappings2, editPolygonsMappings2.image,
                    editPolygonsMappings2.imageFileRight, editPolygonsMappings2.model, null);
        }
        editPolygonsMappings2.hasChangedAorB = true;

    }

    private void wiredTextures(ActionEvent e) {
        //editPolygonsMappings2.textureWired = ((JCheckBoxMenuItem) (e.getSource())).isSelected();
    }

    private void textureDirect(ActionEvent e) {
        //editPolygonsMappings2.iTextureMorphMove.setDistanceABclass(DistanceProxLinear3.class);
        editPolygonsMappings2.distanceABClass = DistanceIdent.class;
        editPolygonsMappings2.hasChangedAorB = true;

    }

    private void saveImageLeft(ActionEvent e) {
        JFileChooser saveImageDeformed = new JFileChooser();
        if (lastDirectory != null)
            saveImageDeformed.setCurrentDirectory(lastDirectory);
        if (saveImageDeformed.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                ImageIO.write(editPolygonsMappings2.image, "jpg", saveImageDeformed.getSelectedFile());
            } catch (IOException ex) {
                Logger.getAnonymousLogger().severe("Cannot save/read" + ex.getMessage());
            }
        }
        lastDirectory = saveImageDeformed.getCurrentDirectory();
    }

    private void saveImageRight(ActionEvent e) {
        JFileChooser saveImageDeformed = new JFileChooser();
        if (lastDirectory != null)
            saveImageDeformed.setCurrentDirectory(lastDirectory);
        try {
            if (saveImageDeformed.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = saveImageDeformed.getSelectedFile();
                try {
                    String ext = "";
                    switch (selectedFile.getName().substring(selectedFile.getName().lastIndexOf(".") + 1).toLowerCase()) {
                        case "jpg" -> {
                            ext = "jpg";
                        }
                        case "png" -> {
                            ext = "png";
                        }
                        default -> {
                            Logger.getLogger(String.valueOf(this.getClass())).severe("Unsupported file format: " + ext);
                        }
                    }
                    if (ImageIO.write(editPolygonsMappings2.testHumanHeadTexturing.zBufferImage(), ext, selectedFile)) {
                        Logger.getLogger(String.valueOf(this.getClass())).info("Image saved successfully: " + selectedFile.getAbsolutePath());
                    } else {
                        Logger.getLogger(String.valueOf(this.getClass())).severe("Failed to save image: " + selectedFile.getAbsolutePath());
                    }
                } catch (IOException ex) {
                    Logger.getAnonymousLogger().severe("Cannot save/read" + ex.getMessage());
                }
            }
        } catch (RuntimeException ex) {
            ex.printStackTrace();
        }
        lastDirectory = saveImageDeformed.getCurrentDirectory();
    }


    private void refiineMatrix(ActionEvent e) {
        editPolygonsMappings2.aDimReduced = editPolygonsMappings2.iTextureMorphMove.distanceAB.aDimReduced;
        editPolygonsMappings2.aDimReduced.setSize(new Dimension((int) (editPolygonsMappings2.aDimReduced.getWidth() * 2), (int) (editPolygonsMappings2.aDimReduced.getHeight() * 5 + 1)));//Demeter
        editPolygonsMappings2.bDimReduced = editPolygonsMappings2.iTextureMorphMove.distanceAB.bDimReduced;
        editPolygonsMappings2.bDimReduced.setSize(new Dimension((int) (editPolygonsMappings2.bDimReduced.getWidth() * 2), (int) (editPolygonsMappings2.bDimReduced.getHeight() * 5 + 1)));
    }

    private void divideItem(ActionEvent e) {
        editPolygonsMappings2.aDimReduced = editPolygonsMappings2.iTextureMorphMove.distanceAB.aDimReduced;
        editPolygonsMappings2.aDimReduced.setSize(new Dimension((int) (editPolygonsMappings2.aDimReduced.getWidth() * 2), (int) (editPolygonsMappings2.aDimReduced.getHeight() / 5)));
        editPolygonsMappings2.bDimReduced = editPolygonsMappings2.iTextureMorphMove.distanceAB.bDimReduced;
        editPolygonsMappings2.bDimReduced.setSize(new Dimension((int) (editPolygonsMappings2.bDimReduced.getWidth() * 2), (int) (editPolygonsMappings2.bDimReduced.getHeight() / 5)));
    }

    private void buttonRenduFil(ActionEvent e) {
        // TODO add your code here
    }

    private void buttonRenduPlein(ActionEvent e) {
        // TODO add your code here
    }

    private void ok(ActionEvent e) {
        VecMeshEditor vecMesh = new VecMeshEditor(this);
        vecMesh.setScene(new Scene());
        vecMesh.getScene().add(getEditPolygonsMappings2().model);
        new Thread(vecMesh).start();
    }

    private void buttonRenderNow(ActionEvent e) {
        // TODO add your code here
    }

    private synchronized void moveLinesDown(ActionEvent e) {
        final String key = getSelectedPointKey();
        if (key == null || key.isEmpty()) {
            return;
        }

        int maxRetries = 100;
        int retries = 0;

        while (retries < maxRetries) {
            boolean removedFromImage = false;
            boolean removedFromModel = false;

            synchronized (editPolygonsMappings2.pointsInImage) {
                if (editPolygonsMappings2.pointsInImage.containsKey(key)) {
                    editPolygonsMappings2.pointsInImage.remove(key);
                    removedFromImage = true;
                }
            }

            if (removedFromImage) {
                System.out.println("Supprimé de pointsInImage : " + key);
            }

            synchronized (editPolygonsMappings2.pointsInModel) {
                if (editPolygonsMappings2.pointsInModel.containsKey(key)) {
                    editPolygonsMappings2.pointsInModel.remove(key);
                    removedFromModel = true;
                }
            }

            if (!removedFromImage && !removedFromModel) {
                break;
            }

            try {
                Thread.sleep(10);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            }

            retries++;
        }

        if (retries >= maxRetries) {
            System.out.println("Maximum de tentatives atteint pour supprimer la clé : " + key);
        }

        editPolygonsMappings2.selectedPointNo = -1;
    }

    private String getSelectedPointKey() {
        return editPolygonsMappings2.landmarkType;
    }

    private void menuItemModifiedVertex3(ActionEvent e) {
        JFileChooser loadImageDeformed = new JFileChooser();
        if (lastDirectory != null)
            loadImageDeformed.setCurrentDirectory(lastDirectory);
        if (loadImageDeformed.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            editPolygonsMappings2.loadTxt3(loadImageDeformed.getSelectedFile());
        }
        lastDirectory = loadImageDeformed.getCurrentDirectory();
    }

    private void menuItemDistance43computeTImeMax(ActionEvent e) {
        ComputeTimeMax computeTimeMax1 = new ComputeTimeMax(this);
        computeTimeMax1.setVisible(true);
    }


    private void initComponents() {
        menuBar1 = new JMenuBar();
        menu2 = new JMenu();
        menuItem1 = new JMenuItem();
        menu10 = new JMenu();
        menuItem19 = new JMenuItem();
        menuItem20 = new JMenuItem();
        menuItemChargeVideoDirectory = new JMenuItem();
        menuItem4 = new JMenuItem();
        menuItem3 = new JMenuItem();
        menuItemLoadResultsFromVideoLeft = new JMenuItem();
        menuItemLoadTxtOut = new JMenuItem();
        menuItemLoadResultsFromVideoRight = new JMenuItem();
        menuItem12 = new JMenuItem();
        menuItem8 = new JMenuItem();
        menuItemSaveImageLeft = new JMenuItem();
        menuItemSaveImageRight = new JMenuItem();
        menuItemFaceDetector = new JMenuItem();
        menuItemLoginWithGoogle = new JMenuItem();
        menu7 = new JMenu();
        menu1 = new JMenu();
        menuItemAddPoint = new JMenuItem();
        menuItemMoveLinesDown = new JMenuItem();
        menuItemMoveLinesLeft = new JMenuItem();
        menuItemMoveColumnsRight = new JMenuItem();
        menuItemMoveRectangle = new JMenuItem();
        menuItem5 = new JMenuItem();
        menuItem6 = new JMenuItem();
        menuItem7 = new JMenuItem();
        menuItemwiredTextures = new JMenuItem();
        menu6 = new JMenu();
        menuItemLoadedModel = new JMenuItem();
        menuItemAddPlane = new JMenuItem();
        menu4 = new JMenu();
        menuItem10 = new JMenuItem();
        menuItem11 = new JMenuItem();
        menuItemStartRenderer = new JMenuItem();
        menuItemRenderVideo = new JMenuItem();
        menuItemStopRenderer = new JMenuItem();
        menuItemStopRender = new JMenuItem();
        menu5 = new JMenu();
        menuItemHDTextures = new JCheckBoxMenuItem();
        checkBoxMenuItemTypeShapePolyogns = new JCheckBoxMenuItem();
        checkBoxMenuItemTypeShapeBezier = new JCheckBoxMenuItem();
        checkBoxMenuItem1 = new JCheckBoxMenuItem();
        checkBoxMenuItemOptimizeGrid = new JCheckBoxMenuItem();
        checkBoxRefiineMatrix = new JMenuItem();
        menuItemDivideItem = new JMenuItem();
        menuItemDistanceBB = new JMenuItem();
        menuItemTextureDict = new JRadioButtonMenuItem();
        menuItemDistBezier2 = new JRadioButtonMenuItem();
        menuItemDistLinearProx1 = new JRadioButtonMenuItem();
        menuItemDistLinearProx2 = new JRadioButtonMenuItem();
        menuItemDistLinearProx3 = new JRadioButtonMenuItem();
        menuItemDistanceLinear4 = new JRadioButtonMenuItem();
        menu9 = new JMenu();
        menuItem2 = new JMenuItem();
        menuItem13 = new JMenuItem();
        label1 = new JLabel();
        menuItem21 = new JMenuItem();
        textField1 = new JTextField();
        menuItem14 = new JMenuItem();
        menuItem15 = new JMenuItem();
        menuItem16 = new JMenuItem();
        menuItem17 = new JMenuItem();
        menuItem18 = new JMenuItem();
        menuItem9 = new JMenuItem();
        menu8 = new JMenu();
        editPolygonsMappings2 = new EditPolygonsMappings();
        menu3 = new JMenu();

        //======== this ========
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

        //======== menuBar1 ========
        {
            menuBar1.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    menuBar1MouseEnteredMenu(e);
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    menuBar1MouseExited(e);
                }
            });

            //======== menu2 ========
            {
                //---- menuItem1 ----
                menuItem1.addActionListener(e -> menuItemLoadImage(e));
                menu2.add(menuItem1);

                //======== menu10 ========
                {
                    //---- menuItem19 ----
                    menuItem19.addActionListener(e -> loadImageRight(e));
                    menu10.add(menuItem19);

                    //---- menuItem20 ----
                    menuItem20.addActionListener(e -> menuItemModifiedVertex3(e));
                    menu10.add(menuItem20);
                }
                menu2.add(menu10);

                //---- menuItemChargeVideoDirectory ----
                menuItemChargeVideoDirectory.addActionListener(e -> chargeVideoDirectory(e));
                menu2.add(menuItemChargeVideoDirectory);

                //---- menuItem4 ----
                menuItem4.addActionListener(e -> menuItemAdd3DModel(e));
                menu2.add(menuItem4);

                //---- menuItem3 ----
                menuItem3.addActionListener(e -> menuItemLoadTxt(e));
                menu2.add(menuItem3);

                //---- menuItemLoadResultsFromVideoLeft ----
                menuItemLoadResultsFromVideoLeft.addActionListener(e -> {
                    loadResultsFromVideoLeft(e);
                });
                menu2.add(menuItemLoadResultsFromVideoLeft);

                //---- menuItemLoadTxtOut ----
                menuItemLoadTxtOut.addActionListener(e -> loadTxtOut(e));
                menu2.add(menuItemLoadTxtOut);

                //---- menuItemLoadResultsFromVideoRight ----
                menuItemLoadResultsFromVideoRight.addActionListener(e -> loadResultsFromVideoRight(e));
                menu2.add(menuItemLoadResultsFromVideoRight);

                //---- menuItem12 ----
                menuItem12.addActionListener(e -> menuItemLandmarksLeft(e));
                menu2.add(menuItem12);

                //---- menuItem8 ----
                menuItem8.addActionListener(e -> menuItemSaveModifiedVertex(e));
                menu2.add(menuItem8);

                //---- menuItemSaveImageLeft ----
                menuItemSaveImageLeft.addActionListener(e -> saveImageLeft(e));
                menu2.add(menuItemSaveImageLeft);

                //---- menuItemSaveImageRight ----
                menuItemSaveImageRight.addActionListener(e -> saveImageRight(e));
                menu2.add(menuItemSaveImageRight);

                //---- menuItemFaceDetector ----
                menuItemFaceDetector.addActionListener(e -> faceDetector(e));
                menu2.add(menuItemFaceDetector);

                //---- menuItemLoginWithGoogle ----
                menuItemLoginWithGoogle.addActionListener(e -> loginWithGoogle(e));
                menu2.add(menuItemLoginWithGoogle);
            }
            menuBar1.add(menu2);

            //======== menu7 ========
            menuBar1.add(menu7);

            //======== menu1 ========
            {
                //---- menuItemAddPoint ----
                menuItemAddPoint.addActionListener(e -> {
                    addPoint(e);
                    addPoint(e);
                });
                menu1.add(menuItemAddPoint);

                //---- menuItemMoveLinesDown ----
                menuItemMoveLinesDown.addActionListener(e -> moveLinesDown(e));
                menu1.add(menuItemMoveLinesDown);

                //---- menuItemMoveLinesLeft ----
                menu1.add(menuItemMoveLinesLeft);

                //---- menuItemMoveColumnsRight ----
                menu1.add(menuItemMoveColumnsRight);

                //---- menuItemMoveRectangle ----
                menu1.add(menuItemMoveRectangle);

                //---- menuItem5 ----
                menu1.add(menuItem5);

                //---- menuItem6 ----
                menuItem6.setFocusable(true);
                menuItem6.setFocusCycleRoot(true);
                menuItem6.setFocusPainted(true);
                menuItem6.setFocusTraversalPolicyProvider(true);
                menuItem6.addActionListener(e -> {
                    menuItemSelectPoint(e);
                    panelModelViewMouseClicked(e);
                });
                menu1.add(menuItem6);

                //---- menuItem7 ----
                menu1.add(menuItem7);

                //---- menuItemwiredTextures ----
                menuItemwiredTextures.addActionListener(e -> wiredTextures(e));
                menu1.add(menuItemwiredTextures);
            }
            menuBar1.add(menu1);

            //======== menu6 ========
            {
                //---- menuItemLoadedModel ----
                menu6.add(menuItemLoadedModel);

                //---- menuItemAddPlane ----
                menuItemAddPlane.addActionListener(e -> {
                    photoPlaneRepresentable(e);
                    addPlane(e);
                });
                menu6.add(menuItemAddPlane);
            }
            menuBar1.add(menu6);

            //======== menu4 ========
            {
                //---- menuItem10 ----
                menuItem10.addActionListener(e -> menuItemHD(e, resolutionOut));
                menu4.add(menuItem10);

                //---- menuItem11 ----
                menuItem11.addActionListener(e -> menuItem4K(e));
                menu4.add(menuItem11);

                //---- menuItemStartRenderer ----
                menuItemStartRenderer.setBackground(new Color(0x00ff66));
                menuItemStartRenderer.addActionListener(e -> startRenderer(e));
                menu4.add(menuItemStartRenderer);

                //---- menuItemRenderVideo ----
                menuItemRenderVideo.addActionListener(e -> renderVideo(e));
                menu4.add(menuItemRenderVideo);

                //---- menuItemStopRenderer ----
                menuItemStopRenderer.setBackground(new Color(0xff3300));
                menuItemStopRenderer.addActionListener(e -> stopRenderer(e));
                menu4.add(menuItemStopRenderer);

                //---- menuItemStopRender ----
                menuItemStopRender.addActionListener(e -> stopRender(e));
                menu4.add(menuItemStopRender);
            }
            menuBar1.add(menu4);

            //======== menu5 ========
            {
                //---- menuItemHDTextures ----
                menuItemHDTextures.addActionListener(e -> menuItemHDTextures(e));
                menu5.add(menuItemHDTextures);

                //---- checkBoxMenuItemTypeShapePolyogns ----
                checkBoxMenuItemTypeShapePolyogns.setSelected(true);
                checkBoxMenuItemTypeShapePolyogns.addActionListener(e -> checkBoxMenuItemPoly(e));
                menu5.add(checkBoxMenuItemTypeShapePolyogns);

                //---- checkBoxMenuItemTypeShapeBezier ----
                checkBoxMenuItemTypeShapeBezier.addActionListener(e -> checkBoxMenuItemBezier(e));
                menu5.add(checkBoxMenuItemTypeShapeBezier);

                //---- checkBoxMenuItem1 ----
                checkBoxMenuItem1.addActionListener(e -> {
                    checkBoxMenuItem1(e);
                });
                menu5.add(checkBoxMenuItem1);

                //---- checkBoxMenuItemOptimizeGrid ----
                checkBoxMenuItemOptimizeGrid.addActionListener(e -> optimizeGrid(e));
                menu5.add(checkBoxMenuItemOptimizeGrid);

                //---- checkBoxRefiineMatrix ----
                checkBoxRefiineMatrix.addActionListener(e -> refiineMatrix(e));
                menu5.add(checkBoxRefiineMatrix);

                //---- menuItemDivideItem ----
                menuItemDivideItem.addActionListener(e -> divideItem(e));
                menu5.add(menuItemDivideItem);

                //---- menuItemDistanceBB ----
                menuItemDistanceBB.addActionListener(e -> menuItem1DistanceBB(e));
                menu5.add(menuItemDistanceBB);

                //---- menuItemTextureDict ----
                menuItemTextureDict.addActionListener(e -> textureDirect(e));
                menu5.add(menuItemTextureDict);

                //---- menuItemDistBezier2 ----
                menuItemDistBezier2.addActionListener(e -> {
                    menuItemClassBezier2(e);
                    menuItemDistBezier2(e);
                });
                menu5.add(menuItemDistBezier2);

                //---- menuItemDistLinearProx1 ----
                menuItemDistLinearProx1.addActionListener(e -> menuItemLinearProx1(e));
                menu5.add(menuItemDistLinearProx1);

                //---- menuItemDistLinearProx2 ----
                menuItemDistLinearProx2.setSelected(true);
                menuItemDistLinearProx2.addActionListener(e -> menuItemLinearProx2(e));
                menu5.add(menuItemDistLinearProx2);

                //---- menuItemDistLinearProx3 ----
                menuItemDistLinearProx3.addActionListener(e -> menuItemLinearProx3(e));
                menu5.add(menuItemDistLinearProx3);

                //---- menuItemDistanceLinear4 ----
                menuItemDistanceLinear4.addActionListener(e -> distanceLinear4(e));
                menu5.add(menuItemDistanceLinear4);

                //======== menu9 ========
                {
                    //---- menuItem2 ----
                    menuItem2.addActionListener(e -> menuItem4Plus(e));
                    menu9.add(menuItem2);

                    //---- menuItem13 ----
                    menuItem13.addActionListener(e -> menuItem13(e));
                    menu9.add(menuItem13);
                    menu9.add(label1);

                    //---- menuItem21 ----
                    menuItem21.addActionListener(e -> menuItemDistance43computeTImeMax(e));
                    menu9.add(menuItem21);

                    //---- textField1 ----
                    menu9.add(textField1);

                    //---- menuItem14 ----
                    menuItem14.addActionListener(e -> menuItem4Plus(e));
                    menu9.add(menuItem14);

                    //---- menuItem15 ----
                    menuItem15.addActionListener(e -> menuItem4Plus(e));
                    menu9.add(menuItem15);

                    //---- menuItem16 ----
                    menuItem16.addActionListener(e -> menuItem4Plus(e));
                    menu9.add(menuItem16);

                    //---- menuItem17 ----
                    menuItem17.addActionListener(e -> menuItem4Plus(e));
                    menu9.add(menuItem17);

                    //---- menuItem18 ----
                    menuItem18.addActionListener(e -> menuItem4Plus(e));
                    menu9.add(menuItem18);
                }
                menu5.add(menu9);
            }
            menuBar1.add(menu5);

            //---- menuItem9 ----
            menuItem9.addActionListener(e -> ok(e));
            menuBar1.add(menuItem9);
        }
        setJMenuBar(menuBar1);

        //---- editPolygonsMappings2 ----
        editPolygonsMappings2.setMinimumSize(new Dimension(800, 600));
        contentPane.add(editPolygonsMappings2, BorderLayout.CENTER);

        //======== menu3 ========
        {
            menu3.setVisible(false);
        }
        contentPane.add(menu3, BorderLayout.NORTH);
        setLocationRelativeTo(getOwner());

        //---- buttonGroup1 ----
        var buttonGroup1 = new ButtonGroup();
        buttonGroup1.add(checkBoxMenuItemTypeShapePolyogns);
        buttonGroup1.add(checkBoxMenuItemTypeShapeBezier);

        //---- buttonGroup2 ----
        var buttonGroup2 = new ButtonGroup();
        buttonGroup2.add(menuItemTextureDict);
        buttonGroup2.add(menuItemDistBezier2);
        buttonGroup2.add(menuItemDistLinearProx1);
        buttonGroup2.add(menuItemDistLinearProx2);
        buttonGroup2.add(menuItemDistLinearProx3);
        buttonGroup2.add(menuItemDistanceLinear4);

        initComponentsI18n();
        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        setTitle(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.this.title", "Morphing"));
        menu2.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menu2.text", "File"));
        menuItem1.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem1.text", "Load image"));
        menu10.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menu10.text", "Distance43 optional file right"));
        menuItem19.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem19.text", "Load right image"));
        menuItem20.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem20.text", "Load right text"));
        menuItemChargeVideoDirectory.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemChargeVideoDirectory.text", "Load video / image directory"));
        menuItem4.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem4.text", "Load 3D model"));
        menuItem3.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem3.text", "Load landmarks (left)"));
        menuItemLoadResultsFromVideoLeft.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemLoadResultsFromVideoLeft.text", "Load video landmarks (left)"));
        menuItemLoadTxtOut.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemLoadTxtOut.text", "Load landmarks (right)"));
        menuItemLoadResultsFromVideoRight.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemLoadResultsFromVideoRight.text", "Load video landmarks (right)"));
        menuItem12.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem12.text", "Save landmarks (left)"));
        menuItem8.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem8.text", "Save landmarks (right)"));
        menuItemSaveImageLeft.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemSaveImageLeft.text", "Save image (left)"));
        menuItemSaveImageRight.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemSaveImageRight.text", "Save image (right)"));
        menuItemFaceDetector.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemFaceDetector.text", "Face detector"));
        menuItemLoginWithGoogle.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemLoginWithGoogle.text", "Login with Google"));
        menu7.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menu7.text", "Edit"));
        menu1.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menu1.text", "Landmarks"));
        menuItemAddPoint.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemAddPoint.text", "Add point"));
        menuItemMoveLinesDown.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemMoveLinesDown.text", "Delete point"));
        menuItemMoveLinesLeft.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemMoveLinesLeft.text", "Move lines left"));
        menuItemMoveColumnsRight.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemMoveColumnsRight.text", "Move columns right"));
        menuItemMoveRectangle.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemMoveRectangle.text", "Move rectangle"));
        menuItem5.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem5.text", "Edit point position"));
        menuItem6.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem6.text", "Select point"));
        menuItem7.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem7.text", "Move point"));
        menuItemwiredTextures.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemwiredTextures.text", "Wired textures"));
        menu6.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menu6.text", "3D Objects"));
        menuItemLoadedModel.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemLoadedModel.text", "Loaded model"));
        menuItemAddPlane.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemAddPlane.text", "Add plane"));
        menu4.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menu4.text", "Render"));
        menuItem10.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem10.text", "HD"));
        menuItem11.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem11.text", "4K"));
        menuItemStartRenderer.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemStartRenderer.text", "Start renderer"));
        menuItemRenderVideo.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemRenderVideo.text", "Render video"));
        menuItemStopRenderer.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemStopRenderer.text", "Stop renderer"));
        menuItemStopRender.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemStopRender.text", "Stop render"));
        menu5.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menu5.text", "Parameters"));
        menuItemHDTextures.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemHDTextures.text", "HD Textures"));
        checkBoxMenuItemTypeShapePolyogns.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.checkBoxMenuItemTypeShapePolyogns.text", "Polygons"));
        checkBoxMenuItemTypeShapeBezier.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.checkBoxMenuItemTypeShapeBezier.text", "Bezier"));
        checkBoxMenuItem1.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.checkBoxMenuItem1.text", "Option 1"));
        checkBoxMenuItemOptimizeGrid.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.checkBoxMenuItemOptimizeGrid.text", "Optimize grid"));
        checkBoxRefiineMatrix.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.checkBoxRefiineMatrix.text", "Refine matrix"));
        menuItemDivideItem.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemDivideItem.text", "Divide matrix"));
        menuItemDistanceBB.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemDistanceBB.text", "Distance BB"));
        menuItemTextureDict.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemTextureDict.text", "Direct texture"));
        menuItemDistBezier2.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemDistBezier2.text", "Distance Bezier 2"));
        menuItemDistLinearProx1.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemDistLinearProx1.text", "Distance Linear 1"));
        menuItemDistLinearProx2.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemDistLinearProx2.text", "Distance Linear 2"));
        menuItemDistLinearProx3.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemDistLinearProx3.text", "Distance Linear 3"));
        menuItemDistanceLinear4.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItemDistanceLinear4.text", "Distance Linear 4"));
        menu9.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menu9.text", "Distance 4+"));
        menuItem2.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem2.text", "42"));
        menuItem13.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem13.text", "43"));
        menuItem21.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem21.text", "Max compute time"));
        textField1.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.textField1.text", "0"));
        menuItem14.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem14.text", "44"));
        menuItem15.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem15.text", "5"));
        menuItem16.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem16.text", "6"));
        menuItem17.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem17.text", "41"));
        menuItem18.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem18.text", "43"));
        menuItem9.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menuItem9.text", "3D Editor"));
        menu8.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menu8.text", "View"));
        menu3.setText(GuiI18nSettings.getString(bundle, "JFrameEditPolygonsMappings.menu3.text", "Menu"));
    }

    private void stopRender(ActionEvent e) {
        stopRenderer(e);
    }

    private JMenuBar menuBar1;
    private JMenu menu2;
    private JMenuItem menuItem1;
    private JMenu menu10;
    private JMenuItem menuItem19;
    private JMenuItem menuItem20;
    private JMenuItem menuItemChargeVideoDirectory;
    private JMenuItem menuItem4;
    private JMenuItem menuItem3;
    private JMenuItem menuItemLoadResultsFromVideoLeft;
    private JMenuItem menuItemLoadTxtOut;
    private JMenuItem menuItemLoadResultsFromVideoRight;
    private JMenuItem menuItem12;
    private JMenuItem menuItem8;
    private JMenuItem menuItemSaveImageLeft;
    private JMenuItem menuItemSaveImageRight;
    private JMenuItem menuItemFaceDetector;
    private JMenuItem menuItemLoginWithGoogle;
    private JMenu menu7;
    private JMenu menu1;
    private JMenuItem menuItemAddPoint;
    private JMenuItem menuItemMoveLinesDown;
    private JMenuItem menuItemMoveLinesLeft;
    private JMenuItem menuItemMoveColumnsRight;
    private JMenuItem menuItemMoveRectangle;
    private JMenuItem menuItem5;
    private JMenuItem menuItem6;
    private JMenuItem menuItem7;
    private JMenuItem menuItemwiredTextures;
    private JMenu menu6;
    private JMenuItem menuItemLoadedModel;
    private JMenuItem menuItemAddPlane;
    private JMenu menu4;
    private JMenuItem menuItem10;
    private JMenuItem menuItem11;
    private JMenuItem menuItemStartRenderer;
    private JMenuItem menuItemRenderVideo;
    private JMenuItem menuItemStopRenderer;
    private JMenuItem menuItemStopRender;
    private JMenu menu5;
    private JCheckBoxMenuItem menuItemHDTextures;
    private JCheckBoxMenuItem checkBoxMenuItemTypeShapePolyogns;
    private JCheckBoxMenuItem checkBoxMenuItemTypeShapeBezier;
    private JCheckBoxMenuItem checkBoxMenuItem1;
    private JCheckBoxMenuItem checkBoxMenuItemOptimizeGrid;
    private JMenuItem checkBoxRefiineMatrix;
    private JMenuItem menuItemDivideItem;
    private JMenuItem menuItemDistanceBB;
    private JRadioButtonMenuItem menuItemTextureDict;
    private JRadioButtonMenuItem menuItemDistBezier2;
    private JRadioButtonMenuItem menuItemDistLinearProx1;
    private JRadioButtonMenuItem menuItemDistLinearProx2;
    private JRadioButtonMenuItem menuItemDistLinearProx3;
    private JRadioButtonMenuItem menuItemDistanceLinear4;
    private JMenu menu9;
    private JMenuItem menuItem2;
    private JMenuItem menuItem13;
    private JLabel label1;
    private JMenuItem menuItem21;
    private JTextField textField1;
    private JMenuItem menuItem14;
    private JMenuItem menuItem15;
    private JMenuItem menuItem16;
    private JMenuItem menuItem17;
    private JMenuItem menuItem18;
    private JMenuItem menuItem9;
    private JMenu menu8;
    private JMenu menu3;

    public static void main(String[] args) {
        FlatLaf.setUseNativeWindowDecorations(true);
        FlatDarkLaf.setup();
        JFrameEditPolygonsMappings jFrameEditPolygonsMappings = new JFrameEditPolygonsMappings();
    }

    @Override
    public void dispose() {
        super.dispose();
        System.exit(0);
    }

    public Rotate getRotate() {
        return rotate;
    }

    public void setRotate(Rotate rotate) {
        this.rotate = rotate;
    }

    public EditPolygonsMappings getEditPolygonsMappings2() {
        return editPolygonsMappings2;
    }

    public void setEditPolygonsMappings2(EditPolygonsMappings editPolygonsMappings2) {
        this.editPolygonsMappings2 = editPolygonsMappings2;
    }
}
