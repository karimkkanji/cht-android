package org.medicmobile.webapp.mobile;

import static org.medicmobile.webapp.mobile.MedicLog.warn;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;

import io.kenkai.android.sdk.core.builders.CFLog;
import io.kenkai.android.sdk.core.utils.CoreConstants;

import org.medicmobile.webapp.mobile.cf_sdk.CfSdkHelper;

public class KenkaiApplication extends Application implements LifecycleEventObserver {
	@Override
	public void onCreate() {
		super.onCreate();
		CfSdkHelper.purgeOversizedLegacyPaperFiles(this);
		CfSdkHelper.prepareWebInstrumentation(this);
		ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
	}

	@Override
	public void onStateChanged(
			@NonNull LifecycleOwner source,
			@NonNull Lifecycle.Event event
	) {
		if (event == Lifecycle.Event.ON_START) {
			CfSdkHelper.prepareWebInstrumentation(this);
		}
		try {
			CoreConstants.INSTANCE.setApiBaseUrl(BuildConfig.KENKAI_API_BASE_URL);
			new CFLog.Builder()
				.init(this)
				.disableAutoCollectAppEvents()
				.disableAutoPageTrack()
				.setLifecycleEvent(event)
				.build();
		} catch (RuntimeException exception) {
			warn(exception, "KenkaiApplication :: Unable to dispatch lifecycle event %s to CF SDK", event);
		}
	}
}
