package id.krr.tools;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

public class KRRTools {

  private final Context context;
  private final Activity activity;
  private Dialog activeDialog;

  public KRRTools(Context context, Activity activity) {
    this.context = context;
    this.activity = activity;
  }

  public void CopyText(String text, String label) {
    try {
      ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
      if (clipboard != null) {
        ClipData clip = ClipData.newPlainText(label == null || label.isEmpty() ? "KRR" : label, text == null ? "" : text);
        clipboard.setPrimaryClip(clip);
        AfterCopy(text == null ? "" : text, true);
        return;
      }
    } catch (Exception e) {
      // fall through
    }
    AfterCopy(text == null ? "" : text, false);
  }

  public String PasteText() {
    try {
      ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
      if (clipboard != null && clipboard.hasPrimaryClip() && clipboard.getPrimaryClip() != null) {
        ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
        if (item != null && item.getText() != null) {
          String result = item.getText().toString();
          AfterPaste(result, true);
          return result;
        }
      }
    } catch (Exception e) {
      // fall through
    }
    AfterPaste("", false);
    return "";
  }

  public void PulseView(final View component, final String animId, int durationMs) {
    if (component == null) {
      AnimationFinished(animId);
      return;
    }
    long dur = durationMs <= 0 ? 180L : (long) durationMs;
    component.animate()
        .scaleX(0.95f)
        .scaleY(0.95f)
        .setDuration(dur / 2)
        .setInterpolator(new AccelerateDecelerateInterpolator())
        .withEndAction(new Runnable() {
          @Override
          public void run() {
            component.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(dur / 2)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(new Runnable() {
                  @Override
                  public void run() {
                    AnimationFinished(animId);
                  }
                })
                .start();
          }
        })
        .start();
  }

  public void BounceView(final View component, final String animId, int durationMs) {
    if (component == null) {
      AnimationFinished(animId);
      return;
    }
    long dur = durationMs <= 0 ? 350L : (long) durationMs;
    component.setTranslationY(-24f);
    component.animate()
        .translationY(0f)
        .setDuration(dur)
        .setInterpolator(new OvershootInterpolator())
        .withEndAction(new Runnable() {
          @Override
          public void run() {
            AnimationFinished(animId);
          }
        })
        .start();
  }

  public void FadeView(final View component, final String animId, double targetAlpha, int durationMs) {
    if (component == null) {
      AnimationFinished(animId);
      return;
    }
    long dur = durationMs <= 0 ? 250L : (long) durationMs;
    float alpha = (float) Math.max(0.0, Math.min(1.0, targetAlpha));
    component.animate()
        .alpha(alpha)
        .setDuration(dur)
        .setInterpolator(new AccelerateDecelerateInterpolator())
        .withEndAction(new Runnable() {
          @Override
          public void run() {
            AnimationFinished(animId);
          }
        })
        .start();
  }

  public void ShowDialog(View containerComponent, final String dialogId, int backgroundColor, float cornerRadiusPx, boolean cancelable) {
    if (activity == null || containerComponent == null) {
      return;
    }
    DismissDialog();
    ViewGroup parent = (ViewGroup) containerComponent.getParent();
    if (parent != null) {
      parent.removeView(containerComponent);
    }
    GradientDrawable bg = new GradientDrawable();
    bg.setColor(backgroundColor == 0 ? Color.WHITE : backgroundColor);
    bg.setCornerRadius(Math.max(0f, cornerRadiusPx));
    containerComponent.setBackground(bg);

    Dialog dialog = new Dialog(activity);
    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
    dialog.setContentView(containerComponent);
    dialog.setCancelable(cancelable);
    if (dialog.getWindow() != null) {
      dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
      dialog.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
    activeDialog = dialog;
    dialog.show();
    DialogOpened(dialogId);
  }

  public void DismissDialog() {
    if (activeDialog != null) {
      if (activeDialog.isShowing()) {
        activeDialog.dismiss();
      }
      activeDialog = null;
      DialogDismissed("");
    }
  }

  public void HideStatusBar() {
    if (activity == null) {
      return;
    }
    activity.runOnUiThread(new Runnable() {
      @Override
      public void run() {
        Window w = activity.getWindow();
        if (w != null) {
          w.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
      }
    });
  }

  public void HideNavigationBar() {
    if (activity == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT) {
      return;
    }
    activity.runOnUiThread(new Runnable() {
      @Override
      public void run() {
        View decor = activity.getWindow().getDecorView();
        int flags = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        decor.setSystemUiVisibility(flags);
      }
    });
  }

  public void EnterFullscreen() {
    if (activity == null) {
      return;
    }
    activity.runOnUiThread(new Runnable() {
      @Override
      public void run() {
        Window w = activity.getWindow();
        if (w == null) {
          return;
        }
        w.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
          w.getDecorView().setSystemUiVisibility(
              View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                  | View.SYSTEM_UI_FLAG_FULLSCREEN
                  | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
      }
    });
  }

  public void ExitFullscreen() {
    if (activity == null) {
      return;
    }
    activity.runOnUiThread(new Runnable() {
      @Override
      public void run() {
        Window w = activity.getWindow();
        if (w == null) {
          return;
        }
        w.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
          w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        }
      }
    });
  }

  public void AfterCopy(String text, boolean success) {}

  public void AfterPaste(String text, boolean success) {}

  public void AnimationFinished(String animId) {}

  public void DialogOpened(String dialogId) {}

  public void DialogDismissed(String dialogId) {}
}
