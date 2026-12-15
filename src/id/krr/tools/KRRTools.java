public void PulseView(final View component, final String animId, int durationMs) {
    if (component == null) {
      AnimationFinished(animId);
      return;
    }
    final long dur = durationMs <= 0 ? 180L : (long) durationMs;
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
