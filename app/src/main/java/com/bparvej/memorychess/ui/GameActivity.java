package com.bparvej.memorychess.ui;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bparvej.memorychess.R;
import com.bparvej.memorychess.ads.AdManager;
import com.bparvej.memorychess.audio.SoundManager;
import com.bparvej.memorychess.model.BotDifficulty;
import com.bparvej.memorychess.model.GameMode;
import com.bparvej.memorychess.model.Peg;
import com.bparvej.memorychess.model.PegColor;
import com.bparvej.memorychess.viewmodel.GameViewModel;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameActivity extends AppCompatActivity {

    private static class Participant {
        final int avatarResId;
        final String name;
        final int score;
        final boolean isWinner;

        Participant(int avatarResId, String name, int score, boolean isWinner) {
            this.avatarResId = avatarResId;
            this.name = name;
            this.score = score;
            this.isWinner = isWinner;
        }
    }

    private GameViewModel viewModel;
    private BoardView boardView;
    private FrameLayout bannerContainer;

    private ImageView btnBack;
    private ImageView btnSoundToggle;
    private TextView tvTurnStatus;
    private TextView tvTimerScore;

    private FrameLayout containerPlayer1;
    private FrameLayout containerPlayer2;
    private FrameLayout containerPlayer3;

    private View ringActiveP1;
    private View ringActiveP2;
    private View ringActiveP3;

    private TextView tvScoreP1;
    private TextView tvScoreP2;
    private TextView tvScoreP3;

    private ObjectAnimator activeRingAnimator;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private PegColor lastRolledColor = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        View root = findViewById(R.id.root_game);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
                Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
                v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
                return WindowInsetsCompat.CONSUMED;
            });
        }

        boardView = findViewById(R.id.board_view);
        bannerContainer = findViewById(R.id.banner_container);

        btnBack = findViewById(R.id.btn_back);
        btnSoundToggle = findViewById(R.id.btn_sound_toggle);
        tvTurnStatus = findViewById(R.id.tv_turn_status);
        tvTimerScore = findViewById(R.id.tv_timer_score);

        containerPlayer1 = findViewById(R.id.container_player1);
        containerPlayer2 = findViewById(R.id.container_player2);
        containerPlayer3 = findViewById(R.id.container_player3);

        ringActiveP1 = findViewById(R.id.ring_active_p1);
        ringActiveP2 = findViewById(R.id.ring_active_p2);
        ringActiveP3 = findViewById(R.id.ring_active_p3);

        tvScoreP1 = findViewById(R.id.tv_score_p1);
        tvScoreP2 = findViewById(R.id.tv_score_p2);
        tvScoreP3 = findViewById(R.id.tv_score_p3);

        MaterialButton btnUndo = findViewById(R.id.btn_undo);
        MaterialButton btnHowToPlay = findViewById(R.id.btn_how_to_play);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showQuitConfirmationDialog();
            }
        });

        viewModel = new ViewModelProvider(this).get(GameViewModel.class);

        viewModel.setBotMoveListener((peg, isMatch, onActionComplete) -> {
            boardView.animatePegReveal(peg, () -> mainHandler.postDelayed(() -> {
                if (!isMatch) {
                    boardView.animatePegHide(peg, onActionComplete);
                } else {
                    playPegCollectAnimation(peg, onActionComplete);
                }
            }, 800));
        });

        AdManager.getInstance().initialize(this);
        bannerContainer.post(() -> AdManager.getInstance().loadAdaptiveBanner(GameActivity.this, bannerContainer));

        setupBoardViewListeners();
        setupHeaderAndAvatarListeners();

        if (btnUndo != null) btnUndo.setOnClickListener(v -> onUndoRequested());
        if (btnHowToPlay != null) btnHowToPlay.setOnClickListener(v -> showHowToPlayDialog());

        observeViewModel();
        showGameModeDialog();
    }

    private void setupHeaderAndAvatarListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> showQuitConfirmationDialog());
        }

        if (btnSoundToggle != null) {
            btnSoundToggle.setOnClickListener(v -> {
                SoundManager.getInstance().toggleMute();
                updateSoundToggleUI();
            });
            updateSoundToggleUI();
        }

        View.OnClickListener listenerP1 = v -> handleAvatarClick(1);
        View.OnClickListener listenerP2 = v -> handleAvatarClick(2);
        View.OnClickListener listenerP3 = v -> handleAvatarClick(3);

        if (containerPlayer1 != null) containerPlayer1.setOnClickListener(listenerP1);
        ImageView avatarP1 = findViewById(R.id.avatar_p1);
        if (avatarP1 != null) avatarP1.setOnClickListener(listenerP1);

        if (containerPlayer2 != null) containerPlayer2.setOnClickListener(listenerP2);
        ImageView avatarP2 = findViewById(R.id.avatar_p2);
        if (avatarP2 != null) avatarP2.setOnClickListener(listenerP2);

        if (containerPlayer3 != null) containerPlayer3.setOnClickListener(listenerP3);
        ImageView avatarP3 = findViewById(R.id.avatar_p3);
        if (avatarP3 != null) avatarP3.setOnClickListener(listenerP3);
    }

    private void updateSoundToggleUI() {
        if (btnSoundToggle != null) {
            boolean isMuted = SoundManager.getInstance().isMuted();
            btnSoundToggle.setImageResource(isMuted ? R.drawable.ic_volume_off : R.drawable.ic_volume_up);
        }
    }

    private void handleAvatarClick(int playerIndex) {
        Integer activeP = viewModel.getActivePlayer().getValue();
        Boolean botThinking = viewModel.getIsBotThinking().getValue();
        GameMode mode = viewModel.getGameMode().getValue();

        if (Boolean.TRUE.equals(botThinking)) {
            Toast.makeText(this, "AI Bot is thinking...", Toast.LENGTH_SHORT).show();
            return;
        }

        if (mode == GameMode.VS_BOT && playerIndex == 2) {
            Toast.makeText(this, "It's the AI Bot's turn!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (activeP != null && activeP == playerIndex) {
            triggerDiceRoll();
        } else {
            Toast.makeText(this, "Wait for Player " + playerIndex + "'s turn!", Toast.LENGTH_SHORT).show();
        }
    }

    private void triggerDiceRoll() {
        if (!Boolean.TRUE.equals(viewModel.getIsDiceRolled().getValue())) {
            SoundManager.getInstance().playDiceRollSound();
            viewModel.rollDice();
        } else {
            Toast.makeText(this, "Dice already rolled! Tap a peg.", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBoardViewListeners() {
        boardView.setInteractionListener(new BoardView.OnBoardInteractionListener() {
            @Override
            public void onPegClicked(Peg peg) {
                if (!Boolean.TRUE.equals(viewModel.getIsDiceRolled().getValue())) {
                    Toast.makeText(GameActivity.this, R.string.roll_first_prompt, Toast.LENGTH_SHORT).show();
                    return;
                }
                if (peg == null || !peg.isHidden()) return;

                boardView.hideFingerHint();
                boolean isMatch = viewModel.checkIsMatch(peg);

                boardView.animatePegReveal(peg, () -> {
                    if (isMatch) {
                        playPegCollectAnimation(peg, () -> viewModel.processPegSelection(peg, true));
                    } else {
                        mainHandler.postDelayed(() -> boardView.animatePegHide(peg, () -> {
                            viewModel.processPegSelection(peg, false);
                        }), 800);
                    }
                });
            }

            @Override
            public void onDiceClicked() {
                triggerDiceRoll();
            }
        });
    }

    private void playPegCollectAnimation(Peg peg, Runnable onComplete) {
        if (peg == null) {
            if (onComplete != null) onComplete.run();
            return;
        }

        float[] pegCoords = new float[2];
        boardView.getPegCenterScreenCoordinates(peg, pegCoords);

        ViewGroup root = findViewById(R.id.root_game);
        if (root == null || (pegCoords[0] == 0f && pegCoords[1] == 0f)) {
            if (onComplete != null) onComplete.run();
            return;
        }

        Integer activeP = viewModel.getActivePlayer().getValue();
        View targetContainer = containerPlayer1;
        if (activeP != null && activeP == 2) targetContainer = containerPlayer2;
        else if (activeP != null && activeP == 3) targetContainer = containerPlayer3;

        if (targetContainer == null || targetContainer.getVisibility() != View.VISIBLE) {
            targetContainer = containerPlayer1;
        }

        int[] rootLoc = new int[2];
        root.getLocationOnScreen(rootLoc);

        int[] targetLoc = new int[2];
        targetContainer.getLocationOnScreen(targetLoc);

        float startX = pegCoords[0] - rootLoc[0];
        float startY = pegCoords[1] - rootLoc[1];

        float endX = targetLoc[0] - rootLoc[0] + (targetContainer.getWidth() / 2f);
        float endY = targetLoc[1] - rootLoc[1] + (targetContainer.getHeight() / 2f);

        // Flying peg badge layout
        FrameLayout flyingBadge = new FrameLayout(this);
        int badgeSize = (int) (boardView.getPegRadius() * 2.2f);
        if (badgeSize <= 0) badgeSize = 60;

        View circleView = new View(this);
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(peg.getColor().getColorInt());
        shape.setStroke(3, Color.WHITE);
        circleView.setBackground(shape);

        TextView tvPlus = new TextView(this);
        tvPlus.setText("+1");
        tvPlus.setTextColor(Color.WHITE);
        tvPlus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvPlus.setTypeface(null, Typeface.BOLD);
        tvPlus.setGravity(Gravity.CENTER);

        flyingBadge.addView(circleView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        flyingBadge.addView(tvPlus, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(badgeSize, badgeSize);
        flyingBadge.setLayoutParams(params);
        flyingBadge.setX(startX - badgeSize / 2f);
        flyingBadge.setY(startY - badgeSize / 2f);

        root.addView(flyingBadge);

        View finalTargetContainer = targetContainer;

        flyingBadge.animate()
                .x(endX - badgeSize / 2f)
                .y(endY - badgeSize / 2f)
                .scaleX(1.35f)
                .scaleY(1.35f)
                .setDuration(550)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(() -> {
                    root.removeView(flyingBadge);

                    // Pulse target container and score badge
                    finalTargetContainer.animate()
                            .scaleX(1.25f)
                            .scaleY(1.25f)
                            .setDuration(120)
                            .withEndAction(() -> finalTargetContainer.animate()
                                    .scaleX(1.0f)
                                    .scaleY(1.0f)
                                    .setDuration(120)
                                    .start())
                            .start();

                    if (onComplete != null) onComplete.run();
                })
                .start();
    }

    private void observeViewModel() {
        viewModel.getPegsLiveData().observe(this, pegs -> boardView.setPegs(pegs));

        viewModel.getIsDiceRolled().observe(this, rolled -> {
            boolean isRolled = Boolean.TRUE.equals(rolled);
            if (!isRolled) {
                lastRolledColor = null;
                boardView.setDiceState(null, false);
                boardView.scheduleIdleFingerHint();
            }
        });

        viewModel.getCurrentTargetColor().observe(this, color -> {
            if (color != null && color != lastRolledColor) {
                lastRolledColor = color;
                boardView.animateLudoDiceRoll(color, null);
            }
        });

        viewModel.getScorePlayer1().observe(this, s1 -> updateScoresAndActiveTurn());
        viewModel.getScorePlayer2().observe(this, s2 -> updateScoresAndActiveTurn());
        viewModel.getScorePlayer3().observe(this, s3 -> updateScoresAndActiveTurn());
        viewModel.getActivePlayer().observe(this, active -> updateScoresAndActiveTurn());
        viewModel.getGameMode().observe(this, mode -> updateScoresAndActiveTurn());
        viewModel.getTimeRemaining().observe(this, time -> updateScoresAndActiveTurn());

        viewModel.getToastMessage().observe(this, message -> {
            if (message != null) {
                Toast.makeText(GameActivity.this, message, Toast.LENGTH_SHORT).show();
                viewModel.clearToast();
            }
        });

        viewModel.getIsGameOver().observe(this, isOver -> {
            if (Boolean.TRUE.equals(isOver)) {
                stopActiveRingAnimation();
                boardView.hideFingerHint();
                showGameOverDialog();
            }
        });

        viewModel.getIsBotThinking().observe(this, thinking -> {
            if (Boolean.TRUE.equals(thinking)) {
                boardView.hideFingerHint();
                tvTurnStatus.setText(R.string.turn_bot);
            }
        });
    }

    private void updateScoresAndActiveTurn() {
        GameMode mode = viewModel.getGameMode().getValue();
        if (mode == null) return;

        Integer p1Score = viewModel.getScorePlayer1().getValue();
        Integer p2Score = viewModel.getScorePlayer2().getValue();
        Integer p3Score = viewModel.getScorePlayer3().getValue();
        Integer activeP = viewModel.getActivePlayer().getValue();

        if (p1Score != null) tvScoreP1.setText(String.valueOf(p1Score));
        if (p2Score != null) tvScoreP2.setText(String.valueOf(p2Score));
        if (p3Score != null) tvScoreP3.setText(String.valueOf(p3Score));

        if (mode == GameMode.SOLO_TIME_ATTACK) {
            containerPlayer1.setVisibility(View.VISIBLE);
            containerPlayer2.setVisibility(View.GONE);
            containerPlayer3.setVisibility(View.GONE);

            Long time = viewModel.getTimeRemaining().getValue();
            tvTurnStatus.setText("Solo Mode");
            if (tvTimerScore != null) {
                tvTimerScore.setVisibility(View.VISIBLE);
                tvTimerScore.setText(" | " + getString(R.string.time_left, time != null ? time : 0));
            }

            highlightActiveTurnRing(1);

        } else if (mode == GameMode.PASS_AND_PLAY_3P) {
            containerPlayer1.setVisibility(View.VISIBLE);
            containerPlayer2.setVisibility(View.VISIBLE);
            containerPlayer3.setVisibility(View.VISIBLE);
            if (tvTimerScore != null) tvTimerScore.setVisibility(View.GONE);

            if (activeP != null && activeP == 1) {
                tvTurnStatus.setText("Panda's Turn (P1)");
            } else if (activeP != null && activeP == 2) {
                tvTurnStatus.setText("Fox's Turn (P2)");
            } else {
                tvTurnStatus.setText("Cat's Turn (P3)");
            }

            highlightActiveTurnRing(activeP != null ? activeP : 1);

        } else if (mode == GameMode.PASS_AND_PLAY_2P) {
            containerPlayer1.setVisibility(View.VISIBLE);
            containerPlayer2.setVisibility(View.VISIBLE);
            containerPlayer3.setVisibility(View.GONE);
            if (tvTimerScore != null) tvTimerScore.setVisibility(View.GONE);

            if (activeP != null && activeP == 2) {
                tvTurnStatus.setText("Fox's Turn (P2)");
            } else {
                tvTurnStatus.setText("Panda's Turn (P1)");
            }

            highlightActiveTurnRing(activeP != null ? activeP : 1);

        } else if (mode == GameMode.VS_BOT) {
            containerPlayer1.setVisibility(View.VISIBLE);
            containerPlayer2.setVisibility(View.VISIBLE);
            containerPlayer3.setVisibility(View.GONE);
            if (tvTimerScore != null) tvTimerScore.setVisibility(View.GONE);

            if (activeP != null && activeP == 2) {
                tvTurnStatus.setText("AI Bot's Turn");
            } else {
                tvTurnStatus.setText("Panda's Turn (P1)");
            }

            highlightActiveTurnRing(activeP != null ? activeP : 1);
        }
    }

    private void highlightActiveTurnRing(int activePlayerIndex) {
        stopActiveRingAnimation();

        View targetRing = null;

        ringActiveP1.setVisibility(View.GONE);
        ringActiveP2.setVisibility(View.GONE);
        ringActiveP3.setVisibility(View.GONE);

        if (activePlayerIndex == 1) {
            targetRing = ringActiveP1;
        } else if (activePlayerIndex == 2) {
            targetRing = ringActiveP2;
        } else if (activePlayerIndex == 3) {
            targetRing = ringActiveP3;
        }

        if (targetRing != null) {
            targetRing.setVisibility(View.VISIBLE);

            PropertyValuesHolder alphaHolder = PropertyValuesHolder.ofFloat("alpha", 0.35f, 1.0f);
            PropertyValuesHolder scaleXHolder = PropertyValuesHolder.ofFloat("scaleX", 1.0f, 1.15f);
            PropertyValuesHolder scaleYHolder = PropertyValuesHolder.ofFloat("scaleY", 1.0f, 1.15f);

            activeRingAnimator = ObjectAnimator.ofPropertyValuesHolder(targetRing, alphaHolder, scaleXHolder, scaleYHolder);
            activeRingAnimator.setDuration(900);
            activeRingAnimator.setRepeatCount(ValueAnimator.INFINITE);
            activeRingAnimator.setRepeatMode(ValueAnimator.REVERSE);
            activeRingAnimator.start();
        }
    }

    private void stopActiveRingAnimation() {
        if (activeRingAnimator != null) {
            activeRingAnimator.cancel();
            activeRingAnimator = null;
        }
    }

    private void onUndoRequested() {
        if (!viewModel.canUndo()) {
            Toast.makeText(this, R.string.no_undo_available, Toast.LENGTH_SHORT).show();
            return;
        }

        AdManager.getInstance().showRewarded(this,
                () -> {
                    viewModel.triggerUndoMove(null);
                    boardView.scheduleIdleFingerHint();
                },
                () -> Toast.makeText(this, "Ad not ready yet. Try again!", Toast.LENGTH_SHORT).show()
        );
    }

    private void showHowToPlayDialog() {
        boardView.hideFingerHint();
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_how_to_play);
        dialog.show();

        if (dialog.getWindow() != null) {
            int dialogWidth = (int) (getResources().getDisplayMetrics().widthPixels * 0.88);
            dialog.getWindow().setLayout(dialogWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        MaterialButton btnClose = dialog.findViewById(R.id.btn_close_how_to_play);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> {
                dialog.dismiss();
                boardView.scheduleIdleFingerHint();
            });
        }
    }

    private void showQuitConfirmationDialog() {
        boardView.hideFingerHint();
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_quit);
        dialog.show();

        if (dialog.getWindow() != null) {
            int dialogWidth = (int) (getResources().getDisplayMetrics().widthPixels * 0.88);
            dialog.getWindow().setLayout(dialogWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        MaterialButton btnCancel = dialog.findViewById(R.id.btn_cancel_quit);
        MaterialButton btnConfirm = dialog.findViewById(R.id.btn_confirm_quit);

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> {
                dialog.dismiss();
                boardView.scheduleIdleFingerHint();
            });
        }

        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(v -> {
                dialog.dismiss();
                finish();
            });
        }
    }

    private void showGameModeDialog() {
        boardView.hideFingerHint();
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_game_mode);
        dialog.setCancelable(false);
        dialog.show();

        if (dialog.getWindow() != null) {
            int dialogWidth = (int) (getResources().getDisplayMetrics().widthPixels * 0.88);
            dialog.getWindow().setLayout(dialogWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        RadioGroup rgModes = dialog.findViewById(R.id.rg_modes);
        LinearLayout layoutDiff = dialog.findViewById(R.id.layout_difficulty);
        RadioButton rbEasy = dialog.findViewById(R.id.rb_easy);
        RadioButton rbHard = dialog.findViewById(R.id.rb_hard);
        Button btnStart = dialog.findViewById(R.id.btn_start_game);

        if (rgModes != null && layoutDiff != null) {
            rgModes.setOnCheckedChangeListener((group, checkedId) -> {
                if (checkedId == R.id.rb_vs_bot) {
                    layoutDiff.setVisibility(View.VISIBLE);
                } else {
                    layoutDiff.setVisibility(View.GONE);
                }
            });
        }

        if (btnStart != null) {
            btnStart.setOnClickListener(v -> {
                GameMode mode = GameMode.VS_BOT;
                if (rgModes != null) {
                    int selectedId = rgModes.getCheckedRadioButtonId();

                    if (selectedId == R.id.rb_solo) {
                        mode = GameMode.SOLO_TIME_ATTACK;
                    } else if (selectedId == R.id.rb_pass_play_2p) {
                        mode = GameMode.PASS_AND_PLAY_2P;
                    } else if (selectedId == R.id.rb_pass_play_3p) {
                        mode = GameMode.PASS_AND_PLAY_3P;
                    } else if (selectedId == R.id.rb_vs_bot) {
                        mode = GameMode.VS_BOT;
                    }
                }

                BotDifficulty difficulty = BotDifficulty.EASY;
                if (mode == GameMode.VS_BOT && rbEasy != null && rbHard != null) {
                    if (rbEasy.isChecked()) difficulty = BotDifficulty.EASY;
                    else if (rbHard.isChecked()) difficulty = BotDifficulty.HARD;
                    else difficulty = BotDifficulty.MEDIUM;
                }

                dialog.dismiss();
                viewModel.startGame(mode, difficulty);
                boardView.scheduleIdleFingerHint();
            });
        }
    }

    private void showGameOverDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_game_over);
        dialog.setCancelable(false);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int dialogWidth = (int) (getResources().getDisplayMetrics().widthPixels * 0.88);
            dialog.getWindow().setLayout(dialogWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        dialog.show();

        // Entrance animation on dialog root card
        View dialogCard = dialog.findViewById(R.id.dialog_root_card);
        if (dialogCard != null) {
            dialogCard.setScaleX(0.6f);
            dialogCard.setScaleY(0.6f);
            dialogCard.setAlpha(0.0f);
            dialogCard.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .alpha(1.0f)
                    .setDuration(450)
                    .setInterpolator(new OvershootInterpolator(1.3f))
                    .start();
        }

        ImageView ivWinnerAvatar = dialog.findViewById(R.id.iv_result_icon);
        if (ivWinnerAvatar != null) {
            ObjectAnimator trophyPulse = ObjectAnimator.ofPropertyValuesHolder(
                    ivWinnerAvatar,
                    PropertyValuesHolder.ofFloat("scaleX", 1.0f, 1.18f),
                    PropertyValuesHolder.ofFloat("scaleY", 1.0f, 1.18f)
            );
            trophyPulse.setDuration(800);
            trophyPulse.setRepeatCount(ValueAnimator.INFINITE);
            trophyPulse.setRepeatMode(ValueAnimator.REVERSE);
            trophyPulse.start();
        }

        TextView tvTitle = dialog.findViewById(R.id.tv_dialog_title);
        TextView tvSubtitle = dialog.findViewById(R.id.tv_dialog_subtitle);
        LinearLayout layoutScoresList = dialog.findViewById(R.id.layout_scores_list);

        GameMode mode = viewModel.getGameMode().getValue();
        int p1 = viewModel.getScorePlayer1().getValue() != null ? viewModel.getScorePlayer1().getValue() : 0;
        int p2 = viewModel.getScorePlayer2().getValue() != null ? viewModel.getScorePlayer2().getValue() : 0;
        int p3 = viewModel.getScorePlayer3().getValue() != null ? viewModel.getScorePlayer3().getValue() : 0;

        List<Participant> list = new ArrayList<>();
        String mainTitle = "Game Over";
        String mainSubtitle = "Match Scorecard";

        if (mode == GameMode.SOLO_TIME_ATTACK) {
            int highScore = viewModel.getSoloHighScore().getValue() != null ? viewModel.getSoloHighScore().getValue() : 0;
            boolean isNewHigh = p1 >= highScore && p1 > 0;
            mainTitle = isNewHigh ? "New High Score! 🎉" : "Time's Up! ⏱️";
            mainSubtitle = "Solo Time Attack Results";

            list.add(new Participant(R.drawable.ic_avatar_panda, "Solo Score", p1, isNewHigh));
            list.add(new Participant(R.drawable.ic_victory_trophy, "Best High Score", Math.max(p1, highScore), false));

            if (isNewHigh) {
                SoundManager.getInstance().playWinSound();
            } else {
                SoundManager.getInstance().playDefeatSound();
            }

        } else if (mode == GameMode.VS_BOT) {
            boolean p1Wins = p1 > p2;
            boolean botWins = p2 > p1;

            if (p1Wins) {
                mainTitle = "Panda Wins! 🏆";
                SoundManager.getInstance().playWinSound();
            } else if (botWins) {
                mainTitle = "AI Bot Wins! 🤖";
                SoundManager.getInstance().playDefeatSound();
            } else {
                mainTitle = "Match Draw! 🤝";
                SoundManager.getInstance().playWinSound();
            }
            mainSubtitle = "Vs AI Bot Scorecard";

            list.add(new Participant(R.drawable.ic_avatar_panda, "Panda (P1)", p1, p1Wins));
            list.add(new Participant(R.drawable.ic_avatar_fox, "AI Bot", p2, botWins));

        } else if (mode == GameMode.PASS_AND_PLAY_2P) {
            boolean p1Wins = p1 > p2;
            boolean p2Wins = p2 > p1;

            if (p1Wins) mainTitle = "Panda Wins! 🏆";
            else if (p2Wins) mainTitle = "Fox Wins! 🏆";
            else mainTitle = "Match Draw! 🤝";

            mainSubtitle = "2 Players Match Results";
            SoundManager.getInstance().playWinSound();

            list.add(new Participant(R.drawable.ic_avatar_panda, "Panda (P1)", p1, p1Wins));
            list.add(new Participant(R.drawable.ic_avatar_fox, "Fox (P2)", p2, p2Wins));

        } else if (mode == GameMode.PASS_AND_PLAY_3P) {
            int maxScore = Math.max(p1, Math.max(p2, p3));

            Participant panda = new Participant(R.drawable.ic_avatar_panda, "Panda (P1)", p1, p1 == maxScore && p1 > 0);
            Participant fox = new Participant(R.drawable.ic_avatar_fox, "Fox (P2)", p2, p2 == maxScore && p2 > 0);
            Participant cat = new Participant(R.drawable.ic_avatar_cat, "Cat (P3)", p3, p3 == maxScore && p3 > 0);

            list.add(panda);
            list.add(fox);
            list.add(cat);

            Collections.sort(list, (a, b) -> Integer.compare(b.score, a.score));

            if (p1 == maxScore && p1 > p2 && p1 > p3) mainTitle = "Panda Wins! 🏆";
            else if (p2 == maxScore && p2 > p1 && p2 > p3) mainTitle = "Fox Wins! 🏆";
            else if (p3 == maxScore && p3 > p1 && p3 > p2) mainTitle = "Cat Wins! 🏆";
            else mainTitle = "Match Draw! 🤝";

            mainSubtitle = "3 Players Match Results";
            SoundManager.getInstance().playWinSound();
        }

        // Set top header avatar to the highest point winner's avatar!
        if (ivWinnerAvatar != null && !list.isEmpty()) {
            ivWinnerAvatar.setImageResource(list.get(0).avatarResId);
        }

        if (tvTitle != null) tvTitle.setText(mainTitle);
        if (tvSubtitle != null) tvSubtitle.setText(mainSubtitle);

        if (layoutScoresList != null) {
            layoutScoresList.removeAllViews();
            for (Participant item : list) {
                View row = getLayoutInflater().inflate(R.layout.item_player_score_row, layoutScoresList, false);

                ImageView ivAvatar = row.findViewById(R.id.iv_player_avatar);
                TextView tvName = row.findViewById(R.id.tv_player_name);
                TextView tvRank = row.findViewById(R.id.tv_player_rank);
                TextView tvScore = row.findViewById(R.id.tv_player_score);

                if (ivAvatar != null) ivAvatar.setImageResource(item.avatarResId);
                if (tvName != null) tvName.setText(item.name);
                if (tvScore != null) {
                    tvScore.setText(item.score + (item.score == 1 ? " Point" : " Points"));
                }

                if (tvRank != null) {
                    if (item.isWinner) {
                        tvRank.setVisibility(View.VISIBLE);
                        tvRank.setText("👑 Winner");
                    } else {
                        tvRank.setVisibility(View.GONE);
                    }
                }

                layoutScoresList.addView(row);
            }
        }

        MaterialButton btnAgain = dialog.findViewById(R.id.btn_play_again);
        MaterialButton btnChangeMode = dialog.findViewById(R.id.btn_change_mode);

        if (btnAgain != null) {
            btnAgain.setOnClickListener(v -> {
                dialog.dismiss();
                AdManager.getInstance().showInterstitial(this, () -> {
                    viewModel.startGame(viewModel.getGameMode().getValue(), viewModel.getBotDifficulty().getValue());
                    boardView.scheduleIdleFingerHint();
                });
            });
        }

        if (btnChangeMode != null) {
            btnChangeMode.setOnClickListener(v -> {
                dialog.dismiss();
                AdManager.getInstance().showInterstitial(this, this::showGameModeDialog);
            });
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopActiveRingAnimation();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopActiveRingAnimation();
    }
}
