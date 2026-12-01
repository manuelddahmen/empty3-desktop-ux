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
import one.empty3.libs.Color;
import one.empty3.libs.Image;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.filechooser.FileFilter;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.ResourceBundle;

/**
 * My class description missing
 *
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class TextureEditor extends JPanel {
    class TextureTransferHandler extends TransferHandler {
        public class MyTransferHandler extends TransferHandler {

            public boolean canImport(TransferSupport info) {
                if (!info.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                    return false;
                }
                return true;
            }

            public boolean importData(TransferSupport support) {
                if (!canImport(support))
                    return false;

                Transferable data = support.getTransferable();
                File f = null;

                try {
                    f = (File) data.getTransferData(DataFlavor.javaFileListFlavor);
                } catch (UnsupportedFlavorException e) {
                    e.printStackTrace();
                } catch (IOException e) {
                    e.printStackTrace();
                }

                boolean done = false;

                String[] extensionsImg = new String[]{"jpg", "jpeg", "png", "gif", "tiff", "ppm"};
                String[] extensionsMov = new String[]{"mpeg", "mpg", "avi", "qt", "mp4"};
                File finalF = f;
                if (Arrays.stream(extensionsImg).anyMatch(s -> s.equals(finalF.getAbsolutePath().substring(finalF.getAbsolutePath().lastIndexOf(".")).toLowerCase()))) {
                    try {
                        tableModelTexture.getLines().add(new one.empty3.apps.gui.TableModelTexture.ModelLine(f, new TextureImg(
                                new Image(ImageIO.read(f))), TextureImg.class));
                        done = true;
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                }
                File finalF1 = f;
                if (Arrays.stream(extensionsMov).anyMatch(s -> s.equals(finalF1.getAbsolutePath().substring(finalF1.getAbsolutePath().lastIndexOf(".")).toLowerCase()))) {
                    TextureMov textureMov = new TextureMov();
                    textureMov.setFile(f);
                    tableModelTexture.getLines().add(new one.empty3.apps.gui.TableModelTexture.ModelLine(f, textureMov,
                            TextureMov.class));
                    done = true;
                }

                return done;
            }

            protected void exportDone(JComponent c, Transferable t, int action) {
            }

            public int getSourceActions(JComponent c) {
                return COPY;
            }
        }

    }


    private one.empty3.apps.gui.MyObservableList<File> fileList = new one.empty3.apps.gui.MyObservableList<>();
    private Color currentColor;
    public int choiceTexType = 0;
    private one.empty3.apps.gui.TableModelTexture tableModelTexture;
    private Main main;
    private File currentDirectory = new File(System.getProperties().getProperty("user.home"));


    public TextureEditor() {
        initComponents();
        tableModelTexture = new one.empty3.apps.gui.TableModelTexture();
        tableModelTexture.addTableModelListener(new TableModelListener() {
            @Override
            public void tableChanged(TableModelEvent e) {
                refreshTable();
            }
        });
        table1.setDragEnabled(true);
        table1.setDropMode(DropMode.INSERT_ROWS);
        table1.setModel(tableModelTexture);
    }

    private void comboBox1ActionPerformed(ActionEvent e) {
        if (choiceTexType == 0) {
            ColorTexture ColorTexture;
            currentColor = new Color(JColorChooser.showDialog(this, "Choose a Color", currentColor));
            ColorTexture = new ColorTexture(currentColor);
            tableModelTexture.getLines().add(new one.empty3.apps.gui.TableModelTexture.ModelLine(null, ColorTexture, ColorTexture.getClass()));
            getMain().getDataModel().addTexture(ColorTexture);
        } else {
            JFileChooser choose = new JFileChooser();
            choose.setFileFilter(new FileFilter() {
                @Override
                public boolean accept(File f) {
                    String extension = f.getName().substring(f.getName().lastIndexOf(".") + 1).toLowerCase();
                    String[] extensions;
                    if (choiceTexType == 1) {
                        extensions = new String[]{"jpg", "jpeg", "png", "gif", "tiff", "ppm"};
                    } else {
                        extensions = new String[]{"mpeg", "mpg", "avi", "qt", "mp4"};
                    }
                    return Arrays.stream(extensions).anyMatch(s -> s.equals(extension) || f.isDirectory());
                }

                @Override
                public String getDescription() {
                    if (choiceTexType == 1) {
                        return "Images";
                    } else {
                        return "Vidéos";
                    }
                }
            });
            choose.setCurrentDirectory(currentDirectory);
            int retour = choose.showOpenDialog(this);
            currentDirectory = choose.getCurrentDirectory();
            if (retour == JFileChooser.APPROVE_OPTION) {
                File sel = choose.getSelectedFile();
                {
                    if (choiceTexType == 1) {
                        try {
                            TextureImg textureImg = new TextureImg(new Image(ImageIO.read(sel)));
                            getMain().getDataModel().addTexture(textureImg);
                            tableModelTexture.getLines().add(new one.empty3.apps.gui.TableModelTexture.ModelLine(sel, textureImg, textureImg.getClass()));
                        } catch (IOException e1) {
                            e1.printStackTrace();
                        }
                    } else {
                        TextureMov textureMov = new TextureMov(sel.getAbsolutePath());
                        getMain().getDataModel().addTexture(textureMov);
                        tableModelTexture.getLines().add(new TableModelTexture.ModelLine(sel, textureMov, textureMov.getClass()));

                    }
                }
            }
        }
        tableModelTexture.initTable();
    }

    private void button3ActionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == button3) {
            choiceTexType = 0;
        } else if (src == button4) {
            choiceTexType = 1;
        } else if (src == button5) {
            choiceTexType = 2;
        } else {
            String text = ((JButton) src).getText();
            switch (text) {
                case "Color":
                    choiceTexType = 0;
                    break;
                case "Image":
                    choiceTexType = 1;
                    break;
                case "Vidéo":
                case "Video":
                    choiceTexType = 2;
                    break;
            }
        }
        comboBox1ActionPerformed(e);
    }

    private void buttonRefreshActionPerformed(ActionEvent e) {

    }

    private void button1ActionPerformed(ActionEvent e) {
        tableModelTexture.initTable();
    }

    private void button2ActionPerformed(ActionEvent e) {
        try {
            if (table1.getSelectedRow() < table1.getRowCount() && table1.getSelectedRow() >= 0
                    && table1.getSelectedRow() < tableModelTexture.getLines().size())
                ((Representable) getMain().getREditor().getRepresentable()).setTexture(tableModelTexture.getLines().get(table1.getSelectedRow()).getiTexture());
        } catch (ArrayIndexOutOfBoundsException ex) {

        }
    }

    private void initComponents() {
        dialogPane = new JPanel();
        contentPanel = new JPanel();
        label1 = new JLabel();
        button3 = new JButton();
        button4 = new JButton();
        updateViewMain1 = new one.empty3.apps.gui.UpdateViewMain();
        button2 = new JButton();
        button1 = new JButton();
        button5 = new JButton();
        scrollPane1 = new JScrollPane();
        table1 = new JTable();
        myObservableList1 = new one.empty3.apps.gui.MyObservableList<>();

        //======== this ========
        setLayout(new BorderLayout());

        //======== dialogPane ========
        {
            dialogPane.setLayout(new BorderLayout());

            //======== contentPanel ========
            {
                contentPanel.setLayout(new BorderLayout(6, 6));
                contentPanel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

                JPanel leftPanel = new JPanel(new BorderLayout(4, 4));
                JPanel controlsGrid = new JPanel(new GridLayout(2, 3, 4, 4));

                //---- label1 ----
                controlsGrid.add(label1);

                //---- button3 ----
                button3.addActionListener(e -> button3ActionPerformed(e));
                controlsGrid.add(button3);

                //---- button4 ----
                button4.addActionListener(e -> button3ActionPerformed(e));
                controlsGrid.add(button4);

                //---- button2 ----
                button2.addActionListener(e -> button2ActionPerformed(e));
                controlsGrid.add(button2);

                //---- button1 ----
                button1.addActionListener(e -> buttonRefreshActionPerformed(e));
                controlsGrid.add(button1);

                //---- button5 ----
                button5.addActionListener(e -> button3ActionPerformed(e));
                controlsGrid.add(button5);

                leftPanel.add(controlsGrid, BorderLayout.NORTH);

                //======== scrollPane1 ========
                {
                    scrollPane1.setDoubleBuffered(true);

                    //---- table1 ----
                    table1.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
                    table1 = new JTable(
                            new Object[][]{{"", ""}
                            },
                            new Object[]{
                                    "Texture", "Text type"
                            }
                    );
                    table1.setVerifyInputWhenFocusTarget(false);
                    table1.setUpdateSelectionOnSort(false);
                    table1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
                    scrollPane1.setViewportView(table1);
                }
                leftPanel.add(scrollPane1, BorderLayout.CENTER);

                contentPanel.add(leftPanel, BorderLayout.CENTER);
                contentPanel.add(updateViewMain1, BorderLayout.EAST);
            }
            dialogPane.add(contentPanel, BorderLayout.CENTER);
        }
        add(dialogPane, BorderLayout.CENTER);

        initComponentsI18n();
        GuiI18nSettings.registerLanguageListener(this::initComponentsI18n);
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle("one.empty3.apps.gui.gui");
        label1.setText(GuiI18nSettings.getString(bundle, "TextureEditor.label1.text", "Texture editor"));
        button3.setText(GuiI18nSettings.getString(bundle, "TextureEditor.button3.text", "Color"));
        button4.setText(GuiI18nSettings.getString(bundle, "TextureEditor.button4.text", "Image"));
        button2.setText(GuiI18nSettings.getString(bundle, "TextureEditor.button2.text", "Apply"));
        button1.setText(GuiI18nSettings.getString(bundle, "TextureEditor.button1.text", "Refresh"));
        button5.setText(GuiI18nSettings.getString(bundle, "TextureEditor.button5.text", "Video"));
    }

    private JPanel dialogPane;
    private JPanel contentPanel;
    private JLabel label1;
    private JButton button3;
    private JButton button4;
    private UpdateViewMain updateViewMain1;
    private JButton button2;
    private JButton button1;
    private JButton button5;
    private JScrollPane scrollPane1;
    private JTable table1;
    private MyObservableList<ITexture> myObservableList1;


    public void refreshTable() {
        tableModelTexture.initTable();
    }

    public void setMain(Main main) {
        this.main = main;
    }


    public Main getMain() {
        return main;
    }
}
