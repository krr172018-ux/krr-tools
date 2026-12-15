package id.krr.tools;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import com.google.appinventor.components.annotations.DesignerComponent;
import com.google.appinventor.components.annotations.SimpleEvent;
import com.google.appinventor.components.annotations.SimpleFunction;
import com.google.appinventor.components.common.ComponentCategory;
import com.google.appinventor.components.runtime.AndroidNonvisibleComponent;
import com.google.appinventor.components.runtime.AndroidViewComponent;
import com.google.appinventor.components.runtime.ComponentContainer;
import com.google.appinventor.components.runtime.EventDispatcher;

@DesignerComponent(
    version = 1,
    versionName = "1.0.0",
    description = "Extension utilitas KRR: Clipboard, Animasi Komponen, Custom Dialog, dan Fullscreen.",
    category = ComponentCategory.EXTENSION,
    nonVisible = true,
    iconName = "icon.png"
)
public class KRRTools extends AndroidNonvisibleComponent {

  private final Context context;
  private final Activity activity;
  private Dialog activeDialog;
  private View dialogContentView;
  private ViewGroup dialogOriginalParent;
  private int dialogOriginalIndex = -1;

  public KRRTools(ComponentContainer container) {
    super(container.$form());
    this.context = container.$context();
    this.activity = container.$context() instanceof Activity
        ? (Activity) container.$context()
        : container.$form();
  }

  // =========================================================================
  // 1. CLIPBOARD
  // =========================================================================

  @SimpleFunction(description = "Menyalin teks ke clipboard perangkat.")
  public void CopyText(String text, String label) {
    String safeLabel = (label == null || label.trim().isEmpty()) ? "KRR_Copy" : label;
    String safeText = text == null ? "" : text;
    try {
      ClipboardManager clipboard =
          (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
      if (clipboard != null) {
        ClipData clip = ClipData.newPlainText(safeLabel, safeText);
        clipboard.setPrimaryClip(clip);
        AfterCopy(safeText, true);
        return;
      }
    } catch (Exception ignored) {
    }
    AfterCopy(safeText, false);
  }

  @SimpleFunction(description = "Mengambil teks terbaru dari clipboard perangkat.")
  public void PasteText() {
    try {
      ClipboardManager clipboard =
          (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
      if (clipboard != null && clipboard.hasPrimaryClip() && clipboard.getPrimaryClip() != null) {
        ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
        if (item != null && item.getText() != null) {
          AfterPaste(item.getText().toString(), true);
          return;
        }
      }
    } catch (Exception ignored) {
    }
    AfterPaste("", false);
  }

  @SimpleEvent(description = "Dipicu setelah operasi salin teks ke clipboard selesai.")
  public void AfterCopy(String text, boolean success) {
    EventDispatcher.dispatchEvent(this, "AfterCopy", text, success);
  }

  @SimpleEvent(description = "Dipicu setelah operasi tempel teks dari clipboard selesai.")
  public void AfterPaste(String text, boolean success) {
    EventDispatcher.dispatchEvent(this, "AfterPaste", text, success);
  }

  // =========================================================================
  // 2. ANIMASI KOMPONEN
  // =========================================================================

  @SimpleFunction(description = "Menjalankan animasi pulse singkat pada komponen (default 180 ms).")
  public void PulseView(final AndroidViewComponent component, final String animId, int durationMs) {
    if (component == null) return;
    final View view = component.getView();
    final String safeId = animId == null ? "" : animId;
    long dur = durationMs <= 0 ? 180L : durationMs;

    view.clearAnimation();
    ObjectAnimator scaleXUp = ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 0.94f, 1f);
    ObjectAnimator scaleYUp = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 0.94f, 1f);
    scaleXUp.setDuration(dur);
    scaleYUp.setDuration(dur);
    scaleXUp.setInterpolator(new AccelerateDecelerateInterpolator());
    scaleYUp.setInterpolator(new AccelerateDecelerateInterpolator());

    AnimatorSet set = new AnimatorSet();
    set.playTogether(scaleXUp, scaleYUp);
    set.addListener(new AnimatorListenerAdapter() {
      @Override
      public void onAnimationEnd(Animator animation) {
        view.setScaleX(1f);
        view.setScaleY(1f);
        AnimationFinished(safeId);
      }
    });
    set.start();
  }

  @SimpleFunction(description = "Menjalankan animasi bounce pada komponen.")
  public void BounceView(final AndroidViewComponent component, final String animId, int durationMs) {
    if (component == null) return;
    final View view = component.getView();
    final String safeId = animId == null ? "" : animId;
    long dur = durationMs <= 0 ? 350L : durationMs;

    view.clearAnimation();
    ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, View.SCALE_X, 0.85f, 1.05f, 1f);
    ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 0.85f, 1.05f, 1f);
    scaleX.setDuration(dur);
    scaleY.setDuration(dur);
    scaleX.setInterpolator(new OvershootInterpolator());
    scaleY.setInterpolator(new OvershootInterpolator());

    AnimatorSet set = new AnimatorSet();
    set.playTogether(scaleX, scaleY);
    set.addListener(new AnimatorListenerAdapter() {
      @Override
      public void onAnimationEnd(Animator animation) {
        view.setScaleX(1f);
        view.setScaleY(1f);
        AnimationFinished(safeId);
      }
    });
    set.start();
  }

  @SimpleFunction(description = "Menjalankan animasi fade pada komponen ke opacity target (0.0 sampai 1.0).")
  public void FadeView(
      final AndroidViewComponent component,
      final String animId,
      float targetAlpha,
      int durationMs) {
    if (component == null) return;
    final View view = component.getView();
    final String safeId = animId == null ? "" : animId;
    long dur = durationMs <= 0 ? 250L : durationMs;
    float clampedAlpha = Math.max(0f, Math.min(1f, targetAlpha));

    ObjectAnimator fade = ObjectAnimator.ofFloat(view, View.ALPHA, view.getAlpha(), clampedAlpha);
    fade.setDuration(dur);
    fade.setInterpolator(new AccelerateDecelerateInterpolator());
    fade.addListener(new AnimatorListenerAdapter() {
      @Override
      public void onAnimationEnd(Animator animation) {
        AnimationFinished(safeId);
      }
    });
    fade.start();
  }

  @SimpleEvent(description = "Dipicu ketika animasi komponen selesai.")
  public void AnimationFinished(String animId) {
    EventDispatcher.dispatchEvent(this, "AnimationFinished", animId);
  }

  // =========================================================================
  // 3. CUSTOM DIALOG
  // =========================================================================

  @SimpleFunction(
      description =
          "Menampilkan komponen Arrangement/CardView sebagai pop-up dialog dengan sudut melengkung.")
  public void ShowDialog(
      AndroidViewComponent containerComponent,
      final String dialogId,
      int backgroundColor,
      float cornerRadiusPx,
      boolean cancelable) {
    if (containerComponent == null || activity == null || activity.isFinishing()) return;
    DismissDialog();

    final String safeId = dialogId == null ? "" : dialogId;
    View view = containerComponent.getView();
    ViewGroup parent = (ViewGroup) view.getParent();
    if (parent != null) {
      dialogOriginalParent = parent;
      dialogOriginalIndex = parent.indexOfChild(view);
      parent.removeView(view);
    }
    dialogContentView = view;

    GradientDrawable bg = new GradientDrawable();
    bg.setColor(backgroundColor);
    bg.setCornerRadius(Math.max(0f, cornerRadiusPx));
    view.setBackground(bg);

    Dialog dialog = new Dialog(activity);
    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
    dialog.setContentView(view);
    dialog.setCancelable(cancelable);
    dialog.setCanceledOnTouchOutside(cancelable);

    if (dialog.getWindow() != null) {
      dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
      dialog.getWindow().setLayout(
          ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    dialog.setOnDismissListener(d -> {
      restoreDialogView();
      activeDialog = null;
      DialogDismissed(safeId);
    });

    activeDialog = dialog;
    dialog.show();
    DialogOpened(safeId);
  }

  @SimpleFunction(description = "Menutup custom dialog yang sedang terbuka.")
  public void DismissDialog() {
    if (activeDialog != null && activeDialog.isShowing()) {
      activeDialog.dismiss();
    } else {
      restore

