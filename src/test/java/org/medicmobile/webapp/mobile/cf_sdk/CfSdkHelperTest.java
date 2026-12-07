package org.medicmobile.webapp.mobile.cf_sdk;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

@RunWith(RobolectricTestRunner.class)
public class CfSdkHelperTest {
	@Rule
	public TemporaryFolder temporaryFolder = new TemporaryFolder();

	@Test
	public void purgeOversizedLegacyPaperFilesInDir_deletesOversizedQueueFilesAndPreservesUserId() throws IOException {
		File filesDir = temporaryFolder.newFolder("files");
		File paperBookDir = new File(filesDir, "CFAndroidPaperDBSDKKey-eCHIS-Kenya");
		assertTrue(paperBookDir.mkdirs());

		File oversizedLogs = writeFile(new File(paperBookDir, "localCFLogsKey.pt"), 2048);
		File logsBackup = writeFile(new File(paperBookDir, "localCFLogsKey.pt.bak"), 128);
		File smallDimensions = writeFile(new File(paperBookDir, "localCFDimensionsKey.pt"), 256);
		File userIdFile = writeFile(new File(paperBookDir, "userIdKey.pt"), 64);

		File unrelatedDir = new File(filesDir, "other_dir");
		assertTrue(unrelatedDir.mkdirs());
		File unrelatedLargeFile = writeFile(new File(unrelatedDir, "localCFLogsKey.pt"), 4096);

		CfSdkHelper.purgeOversizedLegacyPaperFilesInDir(filesDir, 1024L);

		assertFalse(oversizedLogs.exists());
		assertFalse(logsBackup.exists());
		assertTrue(smallDimensions.exists());
		assertTrue(userIdFile.exists());
		assertTrue(unrelatedLargeFile.exists());
	}

	@Test
	public void purgeOversizedLegacyPaperFilesInDir_deletesBothWhenBackupIsOversized() throws IOException {
		File filesDir = temporaryFolder.newFolder("files");
		File paperBookDir = new File(filesDir, "CFAndroidPaperDBSDKKey-eCHIS-Kenya");
		assertTrue(paperBookDir.mkdirs());

		File primaryDimensions = writeFile(new File(paperBookDir, "localCFDimensionsKey.pt"), 128);
		File oversizedBackup = writeFile(new File(paperBookDir, "localCFDimensionsKey.pt.bak"), 2048);

		CfSdkHelper.purgeOversizedLegacyPaperFilesInDir(filesDir, 1024L);

		assertFalse(primaryDimensions.exists());
		assertFalse(oversizedBackup.exists());
	}

	private static File writeFile(File file, int sizeBytes) throws IOException {
		try (FileOutputStream out = new FileOutputStream(file)) {
			out.write(new byte[sizeBytes]);
		}
		return file;
	}
}
