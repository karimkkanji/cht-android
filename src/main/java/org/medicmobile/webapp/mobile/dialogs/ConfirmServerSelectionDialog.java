package org.medicmobile.webapp.mobile.dialogs;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;

import org.medicmobile.webapp.mobile.R;

public class ConfirmServerSelectionDialog extends DialogFragment {
	private static final String TAG = "ConfirmServerSelectionDialog";
	private static final String ARG_SERVER_NAME = "serverName";
	private static final String ARG_SERVER_URL = "serverUrl";

	public interface Listener {
		void onServerSelectionConfirmed(String serverUrl);
	}

	public ConfirmServerSelectionDialog() {
		super();
	}

	public static ConfirmServerSelectionDialog newInstance(String serverName, String serverUrl) {
		ConfirmServerSelectionDialog dialog = new ConfirmServerSelectionDialog();
		Bundle args = new Bundle();
		args.putString(ARG_SERVER_NAME, serverName);
		args.putString(ARG_SERVER_URL, serverUrl);
		dialog.setArguments(args);
		return dialog;
	}

	@NonNull
	@Override
	public Dialog onCreateDialog(Bundle savedInstanceState) {
		Bundle args = getArguments();
		String serverName = args != null ? args.getString(ARG_SERVER_NAME, "") : "";
		String serverUrl = args != null ? args.getString(ARG_SERVER_URL) : null;

		return new AlertDialog.Builder(requireContext())
			.setMessage(String.format(getString(R.string.proceedToServer), serverName))
			.setPositiveButton(getString(R.string.btnContinue), (dialog, which) -> {
				if (serverUrl != null && getActivity() instanceof Listener) {
					((Listener) getActivity()).onServerSelectionConfirmed(serverUrl);
				}
			})
			.setNegativeButton(getString(R.string.btnCancel), (dialog, which) -> { })
			.create();
	}

	public void show(FragmentManager manager) {
		if (manager == null || manager.isStateSaved() || manager.isDestroyed()) {
			return;
		}
		this.show(manager, TAG);
	}
}
