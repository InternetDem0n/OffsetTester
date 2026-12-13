package uk.lgl;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.util.Log;

/** Records lifecycle callbacks for this application's own activities only. */
public class OffsetTesterApplication extends Application {
    private static final String TAG = "OffsetActivityMonitor";

    @Override
    public void onCreate() {
        super.onCreate();
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            private void record(String event, Activity activity) {
                Log.i(TAG, event + " : " + activity.getClass().getName());
            }

            @Override public void onActivityCreated(Activity a, Bundle state) { record("onCreate", a); }
            @Override public void onActivityStarted(Activity a) { record("onStart", a); }
            @Override public void onActivityResumed(Activity a) { record("onResume", a); }
            @Override public void onActivityPaused(Activity a) { record("onPause", a); }
            @Override public void onActivityStopped(Activity a) { record("onStop", a); }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle state) { record("onSaveInstanceState", a); }
            @Override public void onActivityDestroyed(Activity a) { record("onDestroy", a); }
        });
    }
}
