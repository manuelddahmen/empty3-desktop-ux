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

package one.empty3.apps.feature.gui;

import com.github.sarxos.webcam.Webcam;
import one.empty3.apps.feature.ClassSchemaBuilder;
import one.empty3.apps.feature.ThreadEffectDisplay;
import one.empty3.apps.feature.app.replace.javax.imageio.ImageIO;
import one.empty3.apps.feature.gui.LastFrameMotion;
import one.empty3.apps.feature.motion.DiffMotion;
import one.empty3.apps.gui.GuiI18nSettings;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

import one.empty3.library.Point;
import one.empty3.libs.*;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

/*
 * @author Manuel Dahmen
 */
public class LiveEffect extends JFrame {
    private static final String BUNDLE_NAME = "one.empty3.library.core.testing.jvm.Bundle";
    public ThreadEffectDisplay threadEffectDisplay;
    public Dimension[] viewSizes;
    private ClassSchemaBuilder main;
    private JComboBox comboBoxDimenisions;
    private JScrollPane scrollPane2;
    private JComboBox<String> comboBoxMotion;
    private JButton buttonStop1;
    private JScrollPane scrollPane1;
    private JPanel panel1;

    private void comboBoxDimenisionsActionPerformed(ActionEvent e) {
        Dimension selectedItem = threadEffectDisplay.webcam.getViewSizes()[comboBoxDimenisions.getSelectedIndex()];
        comboBoxDimenisions.actionPerformed(e);
    }

    private void stop(ActionEvent e) {
        threadEffectDisplay.stop1();
        init();
    }

    private void initComponents() {
        comboBoxDimenisions = new JComboBox();
        scrollPane2 = new JScrollPane();
        comboBoxMotion = new JComboBox<>();
        buttonStop1 = new JButton();
        scrollPane1 = new JScrollPane();
        panel1 = new JPanel();

        //======== this ========
        setMinimumSize(new Dimension(640, 480));
        var contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));

        //---- comboBoxDimenisions ----
        comboBoxDimenisions.setDoubleBuffered(true);
        comboBoxDimenisions.addActionListener(e -> comboBoxDimenisionsActionPerformed(e));
        topBar.add(comboBoxDimenisions);

        //======== scrollPane2 ========
        {
            scrollPane2.setDoubleBuffered(true);

            //---- comboBoxMotion ----
            comboBoxMotion.setDoubleBuffered(true);
            comboBoxMotion.addItemListener(e -> {
                comboBoxMotionItemStateChanged(e);
            });
            scrollPane2.setViewportView(comboBoxMotion);
        }
        topBar.add(scrollPane2);

        //---- buttonStop1 ----
        buttonStop1.addActionListener(e -> stop(e));
        topBar.add(buttonStop1);

        contentPane.add(topBar, BorderLayout.NORTH);

        //======== scrollPane1 ========
        {
            scrollPane1.setDoubleBuffered(true);

            //======== panel1 ========
            {
                panel1.setForeground(new Color(0xffff66));
                panel1.addComponentListener(new ComponentAdapter() {
                    @Override
                    public void componentResized(ComponentEvent e) {
                        panel1ComponentResized(e);
                    }
                });
                panel1.setLayout(new BorderLayout());
            }
            scrollPane1.setViewportView(panel1);
        }
        contentPane.add(scrollPane1, BorderLayout.CENTER);

        initComponentsI18n();
        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        setTitle(GuiI18nSettings.getString(bundle, "LiveEffect.this.title", "Effect viewer"));
        buttonStop1.setText(GuiI18nSettings.getString(bundle, "LiveEffect.buttonStop1.text", "STOP"));
        int selectedIndex = comboBoxMotion.getSelectedIndex();
        comboBoxMotion.setModel(new DefaultComboBoxModel<>(new String[]{
                GuiI18nSettings.getString(bundle, "LiveEffect.motion.0", "No motion, no effect"),
                GuiI18nSettings.getString(bundle, "LiveEffect.motion.1", "No motion, effect"),
                GuiI18nSettings.getString(bundle, "LiveEffect.motion.2", "Diff motion, no effect"),
                GuiI18nSettings.getString(bundle, "LiveEffect.motion.3", "Diff motion, effect")
        }));
        if (selectedIndex >= 0 && selectedIndex < comboBoxMotion.getItemCount()) {
            comboBoxMotion.setSelectedIndex(selectedIndex);
        }
    }

    public void setFileIn(@NotNull File fileOut) {
        BufferedImage read = null;
        try {
            read = ImageIO.read(fileOut);
            if (read != null) {
                threadEffectDisplay.setImageIn(read);
            } else {
                Logger.getAnonymousLogger().log(Level.INFO, "No image in set after ImageIO.read(fileOut) " +
                        fileOut.getAbsolutePath() + " exists? " + fileOut.exists());
            }
        } catch (RuntimeException ex) {
            Logger.getAnonymousLogger().log(Level.WARNING, "Fichier non trouvé");
        }

    }

    public LiveEffect() {
        initComponents();
        init();
    }

    public void init() {
        threadEffectDisplay
                = new ThreadEffectDisplay();
        threadEffectDisplay.setJpanel(panel1);
        threadEffectDisplay.motion = new LastFrameMotion();
        threadEffectDisplay.start();

        viewSizes = Webcam.getDefault().getViewSizes();

        threadEffectDisplay.motion = new DiffMotion();
        threadEffectDisplay.setMotionActive(true);
        threadEffectDisplay.setEffectActive(true);

        this.comboBoxDimenisions.setModel(new DefaultComboBoxModel(Webcam.getDefault().getViewSizes()));
        this.comboBoxDimenisions.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    threadEffectDisplay.webcam
                            .setViewSize((Dimension) comboBoxDimenisions
                                    .getItemAt(comboBoxDimenisions.getSelectedIndex()));
                } catch (RuntimeException ignored) {

                }
            }
        });

    }

    private void panel1ComponentResized(ComponentEvent e) {
        if (main != null) {
            main.setMaxRes(Math.max(getWidth(), getHeight()));
        }
    }

    private void comboBoxMotionItemStateChanged(ItemEvent e) {
        if (threadEffectDisplay == null) {
            return;
        }
        switch (comboBoxMotion.getSelectedIndex()) {
            case 0:
                //Aucun mouvement, effet
                threadEffectDisplay.motion = new LastFrameMotion();
                threadEffectDisplay.setMotionActive(false);
                threadEffectDisplay.setEffectActive(true);
                break;
            case 1:
                //Aucun mouvement, aucun effet
                threadEffectDisplay.motion = new LastFrameMotion();
                threadEffectDisplay.setMotionActive(false);
                threadEffectDisplay.setEffectActive(false);
                break;
            case 2:
                //Mouvement, effet
                threadEffectDisplay.motion = new DiffMotion();
                threadEffectDisplay.setMotionActive(true);
                threadEffectDisplay.setEffectActive(true);
                break;
            case 3:
                //Mouvement, aucun effet
                threadEffectDisplay.motion = new DiffMotion();
                threadEffectDisplay.setMotionActive(true);
                threadEffectDisplay.setEffectActive(false);
                break;
        }
    }

    public ClassSchemaBuilder getMainWindow() {
        return main;
    }

    public void setMainWindow(ClassSchemaBuilder classSchemaBuilder) {
        this.main = classSchemaBuilder;
        threadEffectDisplay.setMain(main);
        threadEffectDisplay.setDirectEffect(this);
        //main.setMaxRes(100);
    }

}
