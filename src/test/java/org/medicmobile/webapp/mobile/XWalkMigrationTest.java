package org.medicmobile.webapp.mobile;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.io.File;

@RunWith(RobolectricTestRunner.class)
public class XWalkMigrationTest {
	@Rule
	public TemporaryFolder temporaryFolder = new TemporaryFolder();

	@Test
	public void constructor_withNullExternalFilesDir_doesNotThrow() throws Exception {
		Context context = mock(Context.class);
		File internalFiles = temporaryFolder.newFolder("files");
		when(context.getFilesDir()).thenReturn(internalFiles);
		when(context.getExternalFilesDir(null)).thenReturn(null);

		XWalkMigration migration = new XWalkMigration(context);

		assertFalse(migration.hasToMigrate());
	}

	@Test
	public void constructor_withNullInternalAndExternalFilesDir_doesNotThrow() {
		Context context = mock(Context.class);
		when(context.getFilesDir()).thenReturn(null);
		when(context.getExternalFilesDir(null)).thenReturn(null);

		XWalkMigration migration = new XWalkMigration(context);

		assertFalse(migration.hasToMigrate());
	}
}
