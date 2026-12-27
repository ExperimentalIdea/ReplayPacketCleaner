/*
 * Copyright 2025 ExperimentalIdea
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * */
package com.experimentalidea.replaypacketcleaner.gui.listener;

import com.experimentalidea.replaypacketcleaner.ReplayPacketCleaner;
import com.experimentalidea.replaypacketcleaner.gui.MainWindow;
import com.experimentalidea.replaypacketcleaner.gui.ReplayList;
import com.experimentalidea.replaypacketcleaner.job.Job;
import com.experimentalidea.replaypacketcleaner.job.Replay;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.text.DecimalFormat;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class ExportButtonListener implements ActionListener {

    public ExportButtonListener(MainWindow mainWindow, boolean testFlag) {
        Objects.requireNonNull(mainWindow, "mainWindow cannot be null");

        this.mainWindow = mainWindow;
        this.testFlag = testFlag;
    }

    public ExportButtonListener(MainWindow mainWindow) {
        this(mainWindow, false);
    }

    private final MainWindow mainWindow;
    private final boolean testFlag;


    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        ReplayList importList = this.mainWindow.getImportList();
        if (importList.size() == 0) {
            return;
        }

        // Check that there is enough free space
        long importListReplaysSpaceRequired = this.spaceRequired() * 2;
        long activeJobSpaceReservedEstimate = this.spaceReservedEstimate();
        long currentFreeSpace = ReplayPacketCleaner.APP_TMP_FOLDER.getFreeSpace();

        // If less than 115% of the estimated space is available, pop up a warning to the user.
        long warningThreshold = (long) ((importListReplaysSpaceRequired + activeJobSpaceReservedEstimate) * 1.15);
        if (warningThreshold > currentFreeSpace) {
            Object[] options = {"Continue Anyway", "Cancel"};
            int choice = JOptionPane.showOptionDialog(
                    this.mainWindow.getMainFrame(),
                    "You might not have enough free disk space to"
                            + "\nsuccessfully process your selected replay(s)!"
                            + "\n"
                            + "\nFree Space Available: " + this.bytesToGigabytes(currentFreeSpace)
                            + "\nEstimated Free Space Required: " + this.bytesToGigabytes(importListReplaysSpaceRequired + activeJobSpaceReservedEstimate)
                            + "\n"
                            + "\n" + ReplayPacketCleaner.APP_NAME + " requires disk space at"
                            + "\n" + ReplayPacketCleaner.APP_TMP_FOLDER.getPath()
                            + "\nfor creating temporary files while processing replays.",
                    "Low Disk Space Warning!",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE,
                    null,
                    options,
                    options[1]
            );
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        // Open the file chooser
        JFileChooser fileChooser = new JFileChooser() {
            @Override
            public JDialog createDialog(Component parent) {
                JDialog jDialog = super.createDialog(parent);
                jDialog.setMinimumSize(new Dimension(480, 360));
                return jDialog;
            }
        };

        fileChooser.setPreferredSize(new Dimension(640, 480));
        fileChooser.setFileHidingEnabled(false);
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        int returnState = fileChooser.showSaveDialog(this.mainWindow.getMainFrame());

        if (returnState == JFileChooser.APPROVE_OPTION) {
            File selectedDir = fileChooser.getSelectedFile();

            // If less than 115% of the estimated space is available, pop up a warning to the user.
            long exportFreeSpaceRequired = importListReplaysSpaceRequired / 2;
            if ((exportFreeSpaceRequired * 1.15) > selectedDir.getFreeSpace()) {
                Object[] options = {"Continue Anyway", "Cancel"};
                int choice = JOptionPane.showOptionDialog(
                        this.mainWindow.getMainFrame(),
                        "You might not have enough free disk space to export"
                                + "\nyour selected replay(s) to this directory!"
                                + "\n"
                                + "\nFree Space Available: " + this.bytesToGigabytes(selectedDir.getFreeSpace())
                                + "\nEstimated Free Space Required: " + this.bytesToGigabytes(exportFreeSpaceRequired),
                        "Low Disk Space Warning!",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null,
                        options,
                        options[1]
                );
                if (choice != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            this.mainWindow.submitAllAvailableJobs(selectedDir, this.testFlag);
        }

    }

    /// Estimate of the current number of bytes of disk space that may be used for active jobs.
    private long spaceReservedEstimate() {
        long spaceReserved = 0;
        for (Map.Entry<UUID, Job> entry : this.mainWindow.getJobTackerMap().entrySet()) {
            Job job = entry.getValue();
            switch (job.getStatus()) {
                case COMPLETED, CANCELED, FAILED -> {
                    continue;
                }
            }

            Replay replay = job.getReplay();
            long size = replay.getSourceFile().length();
            // If the job is in the preparing phase then a copy may of not been created yet.
            if (job.getStatus() == Job.Status.PREPARING) {
                size *= 2;
            }
            spaceReserved += size;
        }

        return spaceReserved;
    }

    /// Space required for all replays sitting in the Import List
    private long spaceRequired() {
        ReplayList replayList = this.mainWindow.getImportList();
        long spaceRequired = 0;
        for (int i = 0; i < replayList.size(); i++) {
            spaceRequired += replayList.getReplay(i).getSourceFile().length();
        }
        return spaceRequired;
    }

    /// Bytes to gigabytes as a formated string. "X.xx GB"
    private String bytesToGigabytes(long size) {
        return new DecimalFormat("#.00").format(size / 1_000_000_000.0) + " GB";
    }


}
