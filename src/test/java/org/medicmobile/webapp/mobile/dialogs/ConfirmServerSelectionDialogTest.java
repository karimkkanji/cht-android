package org.medicmobile.webapp.mobile.dialogs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;

import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.medicmobile.webapp.mobile.R;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.MockedConstruction;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class ConfirmServerSelectionDialogTest {
	private static final String SERVER_URL = "https://server.example.org";
	private String confirmedUrl;
	private ConfirmServerSelectionDialog dialog;

	public static class StubListenerActivity extends FragmentActivity implements ConfirmServerSelectionDialog.Listener {
		private String lastConfirmedUrl;

		@Override
		public void onServerSelectionConfirmed(String serverUrl) {
			this.lastConfirmedUrl = serverUrl;
		}
	}

	@Before
	public void before() {
		confirmedUrl = null;
		dialog = spy(ConfirmServerSelectionDialog.newInstance("My Server", SERVER_URL));
	}

	@Test
	public void defaultConstructor_canBeInstantiatedByFragmentManager() throws Exception {
		ConfirmServerSelectionDialog instance = ConfirmServerSelectionDialog.class.getConstructor().newInstance();
		assertNotNull(instance);
	}

	@Test
	public void show() {
		FragmentManager fragmentManagerMock = mock(FragmentManager.class);
		when(fragmentManagerMock.isStateSaved()).thenReturn(false);
		when(fragmentManagerMock.isDestroyed()).thenReturn(false);
		doNothing().when(dialog).show(any(FragmentManager.class), anyString());

		dialog.show(fragmentManagerMock);

		verify(dialog).show(fragmentManagerMock, "ConfirmServerSelectionDialog");
		assertNull(confirmedUrl);
	}

	@Test
	public void show_whenStateSaved_doesNotCommitTransaction() {
		FragmentManager fragmentManagerMock = mock(FragmentManager.class);
		when(fragmentManagerMock.isStateSaved()).thenReturn(true);

		dialog.show(fragmentManagerMock);

		verify(dialog, never()).show(any(FragmentManager.class), anyString());
	}

	@Test
	public void show_whenManagerDestroyed_doesNotCommitTransaction() {
		FragmentManager fragmentManagerMock = mock(FragmentManager.class);
		when(fragmentManagerMock.isStateSaved()).thenReturn(false);
		when(fragmentManagerMock.isDestroyed()).thenReturn(true);

		dialog.show(fragmentManagerMock);

		verify(dialog, never()).show(any(FragmentManager.class), anyString());
	}

	@Test
	public void onCreateDialog() {
		StubListenerActivity listenerActivity = spy(new StubListenerActivity());
		doReturn(listenerActivity).when(dialog).getActivity();
		doReturn("Login to %s?").when(dialog).getString(R.string.proceedToServer);
		doReturn("Continue").when(dialog).getString(R.string.btnContinue);
		doReturn("Cancel").when(dialog).getString(R.string.btnCancel);
		doReturn(mock(Context.class)).when(dialog).requireContext();

		AlertDialog dialogMock = mock(AlertDialog.class);
		try (
			MockedConstruction<AlertDialog.Builder> dialogBuilderConstructorMock = mockConstruction(
				AlertDialog.Builder.class,
				(mock, context) -> {
					doReturn(mock).when(mock).setMessage(anyString());
					doReturn(mock).when(mock).setPositiveButton(anyString(), any(DialogInterface.OnClickListener.class));
					doReturn(mock).when(mock).setNegativeButton(anyString(), any(DialogInterface.OnClickListener.class));
					doReturn(dialogMock).when(mock).create();
				}
			)
		) {
			Dialog alertDialog = dialog.onCreateDialog(null);

			assertNull(listenerActivity.lastConfirmedUrl);
			assertEquals(dialogMock, alertDialog);
			assertEquals(1, dialogBuilderConstructorMock.constructed().size());
			AlertDialog.Builder builderMock = dialogBuilderConstructorMock.constructed().get(0);
			verify(builderMock).setMessage("Login to My Server?");
			ArgumentCaptor<DialogInterface.OnClickListener> onClickArgCaptor = ArgumentCaptor.forClass(DialogInterface.OnClickListener.class);
			verify(builderMock).setNegativeButton(ArgumentMatchers.eq("Cancel"), onClickArgCaptor.capture());
			onClickArgCaptor.getValue().onClick(null, 0);
			// Cancelling dialog should not run the confirm action
			assertNull(listenerActivity.lastConfirmedUrl);
			verify(builderMock).setPositiveButton(ArgumentMatchers.eq("Continue"), onClickArgCaptor.capture());
			onClickArgCaptor.getValue().onClick(null, 0);
			// Continuing dialog should notify the host listener
			assertEquals(SERVER_URL, listenerActivity.lastConfirmedUrl);
			assertFalse(SERVER_URL.isEmpty());
		}
	}
}
