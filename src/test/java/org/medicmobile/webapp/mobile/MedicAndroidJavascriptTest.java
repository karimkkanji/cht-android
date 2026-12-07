package org.medicmobile.webapp.mobile;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.DatePickerDialog;
import android.widget.DatePicker;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockedConstruction;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class MedicAndroidJavascriptTest {

	@Test
	public void datePicker_postsDialogCreationToUiThread() {
		EmbeddedBrowserActivity parent = mock(EmbeddedBrowserActivity.class);
		when(parent.isFinishing()).thenReturn(false);
		when(parent.isDestroyed()).thenReturn(false);
		doAnswer(invocation -> {
			Runnable action = invocation.getArgument(0);
			action.run();
			return null;
		}).when(parent).runOnUiThread(any(Runnable.class));

		DatePicker picker = mock(DatePicker.class);
		MedicAndroidJavascript js = new MedicAndroidJavascript(parent);

		try (MockedConstruction<DatePickerDialog> mocked = mockConstruction(
			DatePickerDialog.class,
			(dialogMock, context) -> when(dialogMock.getDatePicker()).thenReturn(picker)
		)) {
			js.datePicker("#dob", "2026-12-07");

			verify(parent).runOnUiThread(any(Runnable.class));
			DatePickerDialog dialog = mocked.constructed().get(0);
			verify(picker).setCalendarViewShown(false);
			verify(picker).setSpinnersShown(true);
			verify(dialog).show();
		}
	}

	@Test
	public void datePicker_whenActivityFinishing_doesNotShowDialog() {
		EmbeddedBrowserActivity parent = mock(EmbeddedBrowserActivity.class);
		when(parent.isFinishing()).thenReturn(true);
		doAnswer(invocation -> {
			Runnable action = invocation.getArgument(0);
			action.run();
			return null;
		}).when(parent).runOnUiThread(any(Runnable.class));

		MedicAndroidJavascript js = new MedicAndroidJavascript(parent);

		try (MockedConstruction<DatePickerDialog> mocked = mockConstruction(DatePickerDialog.class)) {
			js.datePicker("#dob", "2026-12-07");

			verify(parent).runOnUiThread(any(Runnable.class));
			verify(parent, never()).evaluateJavascript(any());
			org.junit.Assert.assertTrue(mocked.constructed().isEmpty());
		}
	}
}
