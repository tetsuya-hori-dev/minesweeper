import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class Mainsweeper {
	//map       地雷の配列0:何もない9:地雷1~8:周囲の地雷の数
	//displayMap画面の配列0:未開封1:開封済み2:旗
	int[][] map;
	int[][] displayMap;
	int totalMines = 0;
	JFrame frame = new JFrame();
	JPanel panel = new JPanel();
	JButton[][] buttons;
	boolean isGameOver = false; // 追加：ゲームオーバー状態を管理するフラグ
	javax.swing.JLabel messageLabel = new javax.swing.JLabel("", javax.swing.SwingConstants.CENTER); // 追加：メッセージ用ラベル
	
	// ★追加：最前面で文字や花火を描画するための透明なパネル
	OverlayPanel overlayPanel = new OverlayPanel();

	public static void main(String[] args) {
		//ゲームボードをインスタンス化
		Mainsweeper game = new Mainsweeper();
		//showDifficultySelecを呼び出す
		game.showDifficultySelect(); 
	}
	//難易度選択をボタンでするための関数
	public void showDifficultySelect() {
		//ボタンに表示する文字列
		String[] options = {"初級","中級","上級","超上級"};
		 // 2. 選択窓を表示し、押されたボタンの番号（0, 1, 2, 3）を変数に受け取る
		int choice = JOptionPane.showOptionDialog(
			null,                               // 親ウィンドウ（今回はなしでOK）
			"ゲームの難易度を選んでください。", // 窓の中に表示するメッセージ
			"難易度選択",                       // 窓のタイトル
			JOptionPane.DEFAULT_OPTION,         // 閉じるボタンなどの種類
			JOptionPane.QUESTION_MESSAGE,       // アイコンの種類（はてなマーク）
			null,                               // カスタムアイコン（なし）
			options,                            // 用意した選択肢の配列
			options[0]                          // 最初から選択されているボタン
		);
		
		//3. もし「×」ボタンなどで窓が閉じられたら、プログラムを終了するガード処理
		if (choice == JOptionPane.CLOSED_OPTION) {
			System.exit(0);
		}
		// 4. 押された番号を変数levelに代入
		int level = choice;
		//5. これまでの関数を順番に呼び出して、ゲーム画面を立ち上げる！
		init(level);
		setMines();
		countMines();
	}
			
	//盤面を表示する関数(デバック用に残す)
	public void printBoard() {
		//ループで表示用のマップをすべて取得
		for (int i = 0; i < displayMap.length; i++) {
			for (int j = 0; j < displayMap[0].length; j++) {
				//表示用マップが2(旗)なら
				if (displayMap[i][j] == 2) {
					//🚩を表示する
					System.out.print("🚩");
				//表示用マップが0(未開封)なら
				} else if (displayMap[i][j] == 0) {
					//■を表示する
					System.out.print("■");
				} else {
					//マップが9(地雷)なら
					if (map[i][j] == 9) {
					//💣を表示する
					System.out.print("💣");
					}else {
						//マップを表示する
						System.out.print(map[i][j]);
					}
				}
			}
			//改行する
			System.out.println();
		}
	}
	
	//画面を表示する関数
	public void updateScreen() {
		//ループで表示用のマップをすべて取得
		for (int i = 0; i < displayMap.length; i++) {
			for (int j = 0; j < displayMap[0].length; j++) {
				//表示用マップが2(旗)なら
				if (displayMap[i][j] == 2) {
					//指定のマスに🚩を表示する
					buttons[i][j].setText("🚩");
				//表示用マップが0(未開封)なら
				} else if (displayMap[i][j] == 0) {
					//指定のマスに■を表示する
					 buttons[i][j].setText("■");
				} else {
					//マップが9(地雷)なら
					if (map[i][j] == 9) {
						//指定のマスに💣を表示する
						buttons[i][j].setText("💣");
					}else {
						//指定のマスにマップを表示する
						buttons[i][j].setText(map[i][j] + "");
					}
				}
			}
		}
	}
	
	//盤面の初期化関数
	public void init(int level) {//選択した難易度によってマス目と
		switch(level) {			 //地雷の数を変更
		case 0:					 //盤面を作成する
			map = new int[9][9];			//隠れたマップのインスタンス化
			displayMap = new int[9][9];		//表面マップのインスタンス化
			buttons = new JButton[9][9];	//ボタンのインスタンス化
			totalMines = 10;				//地雷の総数の決定
			break;
		case 1:
			map = new int[16][16];
			displayMap = new int[16][16];
			buttons = new JButton[16][16];
			totalMines = 40;
			break;
		case 2:
			map = new int[22][22];
			displayMap = new int[22][22];
			buttons = new JButton[22][22];
			totalMines = 99;
			break;
		case 3:
			map = new int[22][22];
			displayMap = new int[22][22];
			buttons = new JButton[22][22];
			totalMines = 200;
			break;
		default:
			map = new int[9][9];
			displayMap = new int[9][9];
			buttons = new JButton[9][9];
			totalMines = 10;
			break;
		}
		//隠れたマップをループで作製
		for(int i = 0; i < map.length; i++) {
			for(int j = 0; j < map[0].length; j++) {
				map[i][j] = 0;
			}
		}
		//表示マップをループで作製
		for(int i = 0; i < displayMap.length; i++) {
			for(int j = 0; j < displayMap[0].length; j++) {
				displayMap[i][j] = 0;
			}
		}

		//ボタンをループで作成
		for(int i = 0; i < buttons.length; i++) {
			for(int j = 0; j < buttons[0].length; j++) {
				int row = i;
				int col = j;
				
				buttons[i][j] = new JButton();
				buttons[i][j].addMouseListener(new java.awt.event.MouseAdapter() {
					//マウスで操作できるようにする為の関数
					@Override
					public void mousePressed(MouseEvent e) {
						if(isGameOver) {
							return;
						}
		
						//左クリックならマスを開ける
						if(SwingUtilities.isLeftMouseButton(e)) {
							openCell(row, col);
						}
						//右クリックなら旗を立てるか旗をとる
						if(SwingUtilities.isRightMouseButton(e)) {
							toggleFlag(row, col);
						}
						//画面を更新する
						updateScreen();
						//勝利判定を行う
						if (checkWin() == true) {
							isGameOver = true;
							updateScreen();
							// ★画面上のラベルにクリアを表示
					        messageLabel.setText("GAME CLEAR!");
					        messageLabel.setForeground(java.awt.Color.BLUE); // 文字を青色にする
					        
					        // ★追加：中央表示と花火のトリガーを引く
					        overlayPanel.triggerWin();
						}
					}
				});
				//ボタンをパネルにセット
				panel.add(buttons[row][col]);
			}
		}
		//パネルをマップと同じサイズで作成
		panel.setLayout(new java.awt.GridLayout(map.length,map[0].length));
		//メッセージラベルの文字サイズを少し大きくする（お好みで）
		messageLabel.setFont(new java.awt.Font("MS Gothic", java.awt.Font.BOLD, 16));
		//フレーム全体のレイアウトを東西南北（BorderLayout）に設定
		frame.setLayout(new java.awt.BorderLayout());
		frame.add(messageLabel, java.awt.BorderLayout.NORTH); // 上部にメッセージ
		frame.add(panel, java.awt.BorderLayout.CENTER);       // 中央にゲーム盤面
		
		//最前面レイヤーに花火・中央文字パネルをセットして有効化する
		frame.setGlassPane(overlayPanel);
		overlayPanel.setVisible(true);

		//フレームのサイズ
		// ★ボタン1マスの大きさを「25×25ピクセル」にしてコンパクトに設定
		int btnSize = 35;
		for(int i = 0; i < buttons.length; i++) {
			for(int j = 0; j < buttons[0].length; j++) {
				// (すでにあるpanel.addなどの処理の近く、またはループの最後に以下を追加)
				buttons[i][j].setPreferredSize(new java.awt.Dimension(btnSize, btnSize));
				java.awt.Font defaultFont = buttons[i][j].getFont();
				// 文字がはみ出ないようにフォントサイズも少し小さく調整（11マスのサイズに合わせる）
				buttons[i][j].setFont(new java.awt.Font(defaultFont.getName(), java.awt.Font.BOLD, 14));
				buttons[i][j].setMargin(new java.awt.Insets(-5, -5, -5, -5)); // ボタン内の余白をゼロに
			}
		}

		// (中略：panelのレイアウト設定や、messageLabel、overlayPanelの設定はそのまま)

		//中身（ボタンやラベル）に合わせてフレームの大きさを自動でピッタリ密着させる
		frame.pack(); 
		//ウィンドウを画面の真ん中に配置する
		frame.setLocationRelativeTo(null); 
		//ウィンドウを閉じたらプログラム終了
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		//ウィンドウを画面に表示する
		frame.setVisible(true);
	}
	
	//地雷の設置関数
	public void setMines() {
		//カウント変数を用意
		int count = 0;
		//カウントが地雷の設置数になるまでループ
		while(count < totalMines) {
			//座標をランダムに取得
			int i = (int)(Math.random() * map.length);
			int j = (int)(Math.random() * map[0].length);
			//取得した座標に地雷があるか確認
			if (map[i][j] != 9) {
				//なければ地雷をセット
				map[i][j] = 9;
				count += 1;
			}
		}
	}
	
	//周囲の地雷のカウント関数
	public void countMines() {
		//まずすべてのマスを取得
		for(int i = 0; i < map.length; i++) {
			for(int j = 0; j < map[0].length; j++) {
				//取得したマスが地雷でなければ
				if(map[i][j] != 9) {
					//地雷のカウント変数を用意
					int minesCount = 0;
					//周囲8マスを調べる
					for(int di = -1; di <= 1;di++) {
						for(int dj = -1; dj <= 1;dj++) {
							//調べるマスが盤面からはみ出ないようにする
							if(i + di >= 0 && j + dj >= 0 && i + di < map.length && j + dj < map[0].length) {
								//地雷があればカウント+1
								if (map[i + di][j + dj] == 9) {
									minesCount += 1;
								}
							}
						}
					}
					map[i][j] = minesCount;//mapに周囲の地雷の個数を記録
				}
			}
		}
	}
	
	//マスを開ける関数(周りのマスが地雷でなければそこも開く)
	public void openCell(int i, int j) {
		//指定された座標が、盤面の外になっていないかチェック
		if(i < 0 || i >= map.length || j < 0 || j >= map[0].length) {
			return;
		}
		//displayMapを見て、そのマスが未開封以外かをチェック
		//未開封以外なら終了
		if (displayMap[i][j] != 0) {
			return;
		}
		//指定された座標に地雷があれば終了
		if (map[i][j] == 9) {
			isGameOver = true;
			// すべての地雷を表示状態にする
	        for (int r = 0; r < map.length; r++) {
	            for (int c = 0; c < map[0].length; c++) {
	                if (map[r][c] == 9) {
	                    displayMap[r][c] = 1;
	                }
	            }
	        }
	        updateScreen();
	        
	        // ★画面上のラベルにゲームオーバーを表示
	        messageLabel.setText("GAME OVER");
	        messageLabel.setForeground(java.awt.Color.RED); // 文字を赤色にする
	        
	        // ★追加：中央表示（ゲームオーバー）のトリガーを引く
	        overlayPanel.triggerGameOver();
	        
	        return;
		} else { 
			displayMap[i][j] = 1;//指定された座標を開く
			//周りに地雷がなければopenCellを呼びだして周りのマスを開く
			if (map[i][j] == 0) {
				for(int di = -1; di <= 1;di++) {
					for(int dj = -1; dj <= 1;dj++) {
						openCell(i + di,j + dj);
					}
				}
			}
		}
	}
	
	//旗をたてる・外す関数
	public void toggleFlag(int i, int j) {
		//指定された座標が、盤面の外になっていないかチェック
		if(i < 0 || i >= map.length || j < 0 || j >= map[0].length) {
			return;
		}
		//すでに開いたマス(1)なら終了
		if (displayMap[i][j] == 1) {
			return;
		}
		//マスが未開封(0)なら旗(2)を立てる
		if (displayMap[i][j] == 0) {
			displayMap[i][j] = 2;
		//旗が立ってる(2)なら未開封(0)にする
		} else if (displayMap[i][j] == 2) {
			displayMap[i][j] = 0;
		}
	}
	
	//クリア判定関数
	public boolean checkWin() {
		//ループですべてのマスを取得
		for(int i = 0; i < map.length; i++) {
			for(int j = 0; j < map[0].length; j++) {
				//mapが9(地雷)のマス以外で
				if(map[i][j] != 9) {
					//displayMapが0(未開封)があるなら
					if(displayMap[i][j] != 1) {
						//まだクリアしてない
						return false;
					}
				}
			}
		}
		//0(未開封)がなければクリア
		return true;
	}

	// ゲーム盤面の最前面に重なって花火や爆発、大きな文字を描画するコンポーネントクラス
	class OverlayPanel extends JPanel {
		private String text = "";
		private Color textColor = Color.BLACK;
		private List<Particle> particles = new ArrayList<>();
		private Timer animationTimer;
		private Random rand = new Random();

		public OverlayPanel() {
			setOpaque(false); // 背景を透明にして下のボタンが見えるようにする
				
			// アニメーション用のタイマー（約60FPSで再描画）
			animationTimer = new Timer(16, e -> {
				if (text.contains("CLEAR")) {
					// 定期的に新しい花火を自動で打ち上げる
					if (rand.nextInt(25) == 0) {
						launchFirework();
					}
				}
				// 粒子の移動と寿命の更新
				for (int i = particles.size() - 1; i >= 0; i--) {
					Particle p = particles.get(i);
					p.update();
					if (p.alpha <= 0) {
						particles.remove(i);
					}
				}
				repaint();
			});
		}

		public void triggerWin() {
			this.text = "GAME CLEAR";
			this.textColor = new Color(0, 102, 204); // 鮮やかな青色
			launchFirework(); // 最初の一発
			animationTimer.start();
		}

		// ★大幅変更：ゲームオーバー時もタイマーをスタートさせ、爆発を起こす
		public void triggerGameOver() {
			this.text = "GAME OVER";
			this.textColor = new Color(204, 0, 0); // 鮮やかな赤色
			launchExplosion(); // 画面中央で大爆発
			animationTimer.start(); // アニメーション開始
		}

		// クリア用の花火（ふわっと広がる）
		private void launchFirework() {
			int startX = rand.nextInt(Math.max(100, getWidth() - 100)) + 50;
			int startY = rand.nextInt(Math.max(100, getHeight() - 200)) + 50;
			Color fireworkColor = new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
				
			for (int angle = 0; angle < 360; angle += 6) {
				double radians = Math.toRadians(angle);
				double speed = rand.nextDouble() * 4 + 2;
				// isExplosion = false (通常の重力で落ちる花火)
				particles.add(new Particle(startX, startY, Math.cos(radians) * speed, Math.sin(radians) * speed, fireworkColor, false));
			}
		}

		// ★追加：ゲームオーバー用の大爆発（超高速で飛び散り、煙のように広がる）
		private void launchExplosion() {
			// 画面の真ん中を爆発の中心点にする
			int centerX = getWidth() / 2;
			int centerY = getHeight() / 2;

			// 大量の爆発粒子（炎と火花と煙）を生成
			for (int i = 0; i < 300; i++) {
				double angle = rand.nextDouble() * 360;
				double radians = Math.toRadians(angle);
				// 花火よりかなり速いスピードで飛び散らせる
				double speed = rand.nextDouble() * 12 + 3; 

				// 赤・オレンジ・黄色の炎の色をランダムに混ぜる
				Color flameColor;
				int colorType = rand.nextInt(3);
				if (colorType == 0) {
					flameColor = new Color(255, rand.nextInt(50), 0);       // 赤みの強い炎
				} else if (colorType == 1) {
					flameColor = new Color(255, rand.nextInt(100) + 100, 0); // オレンジ〜黄色
				} else {
					flameColor = new Color(100, 100, 100, 150);             // 灰色の煙
				}

				// isExplosion = true (直線的に激しく吹き飛ぶ爆発粒子)
				Particle p = new Particle(centerX, centerY, Math.cos(radians) * speed, Math.sin(radians) * speed, flameColor, true);
				// 爆発を目立たせるため、粒の大きさをランダムにバラつかせる
				p.size = rand.nextInt(8) + 4; 
				particles.add(p);
			}
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			if (text.isEmpty()) {
				return;
			}

			Graphics2D g2d = (Graphics2D) g;
			// 前回のエラーを修正した正しいアンチエイリアス設定
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

			// --- 1. 花火・爆発（粒子）の描画 ---
			for (Particle p : particles) {
				g2d.setColor(p.color);
				g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, p.alpha));
				g2d.fillOval((int) p.x, (int) p.y, p.size, p.size);
			}

			// --- 2. 画面真ん中の大きな文字の描画 ---
			g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
			g2d.setFont(new Font("Arial Black", Font.BOLD, 42));

			// 文字の影
			g2d.setColor(new Color(255, 255, 255, 200)); 
			FontMetrics fm = g2d.getFontMetrics();
			int x = (getWidth() - fm.stringWidth(text)) / 2;
			int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
			g2d.drawString(text, x + 3, y + 3);

			// 本文
			g2d.setColor(textColor);
			g2d.drawString(text, x, y);
		}
	}

	// 花火と爆発の粒子一粒一粒のデータを管理するクラス
	class Particle {
		double x, y;     // 座標
		double vx, vy;   // 速度
		Color color;     // 色
		float alpha = 1.0f; // 透明度
		int size = 6;    // 粒の大きさ
		boolean isExplosion; // ★追加：爆発の粒子かどうかのフラグ

		public Particle(double x, double y, double vx, double vy, Color color, boolean isExplosion) {
			this.x = x;
			this.y = y;
			this.vx = vx;
			this.vy = vy;
			this.color = color;
			this.isExplosion = isExplosion;
		}

		public void update() {
			x += vx;
			y += vy;
				
			if (isExplosion) {
				// 爆発のときは、空気抵抗でだんだん勢いが落ちるリアルな動きにする
				vx *= 0.94;
				vy *= 0.94;
				alpha -= 0.025f; // 激しく燃えてすぐ消えるように少し早めに消滅させる
			} else {
				// 通常の花火のときは、ほんの少しずつ重力で下に落ちる
				vy += 0.05;
				alpha -= 0.015f;
			}
				
			if (alpha < 0) {
				alpha = 0;
			}
		}
	}
}