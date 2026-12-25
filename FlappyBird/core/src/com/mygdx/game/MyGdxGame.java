package com.mygdx.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;

import java.util.Random;


public class MyGdxGame extends ApplicationAdapter {

	// Estados de la partida
	static final int WAITING = 0;
	static final int PLAYING = 1;
	static final int GAME_OVER = 2;

	static final float FLAP_SECONDS = 0.1f;

	SpriteBatch batch;
	Texture background;
	Texture gameover;
	BitmapFont scoreFont;
	BitmapFont bestFont;
	Preferences preferences;

	Texture[] birds;
	float flapTime = 0;
	float birdY = 0;
	float velocity = 0;
	Circle birdCircle;

	int gameState = WAITING;
	int score = 0;
	int bestScore = 0;
	int scoringTube = 0;

	// Las velocidades están pensadas para 60 imágenes por segundo
	float gravity = 2;
	float tubeVelocity = 4;

	Texture topTube;
	Texture bottomTube;
	float gap = 400;
	Random randomGenerator;
	int numberOfTubes = 4;
	float[] tubeX = new float[numberOfTubes];
	float[] tubeOffset = new float[numberOfTubes];
	float distanceBetweenTubes;
	Rectangle[] topTubeRectangles = new Rectangle[numberOfTubes];
	Rectangle[] bottomTubeRectangles = new Rectangle[numberOfTubes];

	@Override
	public void create () {
		batch = new SpriteBatch();
		background = new Texture("background.png");
		gameover = new Texture("gameover.png");
		birdCircle = new Circle();
		scoreFont = new BitmapFont();
		scoreFont.setColor(Color.WHITE);
		scoreFont.getData().setScale(10);
		bestFont = new BitmapFont();
		bestFont.setColor(Color.WHITE);
		bestFont.getData().setScale(5);

		birds = new Texture[2];
		birds[0] = new Texture("flappybirdup.png");
		birds[1] = new Texture("flappybirddown.png");

		topTube = new Texture("toptube.png");
		bottomTube = new Texture("bottomtube.png");
		randomGenerator = new Random();
		distanceBetweenTubes = Gdx.graphics.getWidth() * 3 / 4;

		preferences = Gdx.app.getPreferences("flappybird");
		bestScore = preferences.getInteger("best", 0);

		startGame();
	}

	public void startGame() {
		birdY = Gdx.graphics.getHeight() / 2 - birds[0].getHeight() / 2;
		velocity = 0;
		score = 0;
		scoringTube = 0;

		for (int i = 0; i < numberOfTubes; i++) {
			tubeOffset[i] = randomOffset();
			tubeX[i] = Gdx.graphics.getWidth() / 2 - topTube.getWidth() / 2 + Gdx.graphics.getWidth() + i * distanceBetweenTubes;
			topTubeRectangles[i] = new Rectangle();
			bottomTubeRectangles[i] = new Rectangle();
		}
	}

	private float randomOffset() {
		return (randomGenerator.nextFloat() - 0.5f) * (Gdx.graphics.getHeight() - gap - 200);
	}

	@Override
	public void render () {
		float delta = Gdx.graphics.getDeltaTime();

		if (gameState == PLAYING) {
			if (Gdx.input.justTouched()) {
				velocity = -30;
			}
			// El tope evita un salto enorme si el móvil se queda parado un momento
			update(Math.min(delta, 0.05f) * 60);
		} else if (Gdx.input.justTouched()) {
			if (gameState == GAME_OVER) {
				startGame();
			}
			gameState = PLAYING;
		}

		if (gameState != GAME_OVER) {
			flapTime += delta;
		}

		draw();
	}

	/** Avanza la partida. Un paso de 1 es una imagen a 60 por segundo. */
	void update(float step) {
		velocity += gravity * step;
		birdY -= velocity * step;

		// No se puede pasar por encima de los tubos
		float ceiling = Gdx.graphics.getHeight() - birds[0].getHeight();
		if (birdY > ceiling) {
			birdY = ceiling;
			velocity = 0;
		}

		birdCircle.set(Gdx.graphics.getWidth() / 2, birdY + birds[0].getHeight() / 2, birds[0].getWidth() / 2);

		boolean hit = birdY <= 0;
		for (int i = 0; i < numberOfTubes; i++) {
			tubeX[i] -= tubeVelocity * step;
			if (tubeX[i] < -topTube.getWidth()) {
				tubeX[i] += numberOfTubes * distanceBetweenTubes;
				tubeOffset[i] = randomOffset();
			}

			// Los tubos llegan siempre hasta el borde, aunque la pantalla sea más alta que la imagen
			float topY = Gdx.graphics.getHeight() / 2 + gap / 2 + tubeOffset[i];
			topTubeRectangles[i].set(tubeX[i], topY, topTube.getWidth(), Math.max(topTube.getHeight(), Gdx.graphics.getHeight() - topY));
			float bottomEnd = topY - gap;
			float bottomHeight = Math.max(bottomTube.getHeight(), bottomEnd);
			bottomTubeRectangles[i].set(tubeX[i], bottomEnd - bottomHeight, bottomTube.getWidth(), bottomHeight);

			hit |= Intersector.overlaps(birdCircle, topTubeRectangles[i]) || Intersector.overlaps(birdCircle, bottomTubeRectangles[i]);
		}

		if (tubeX[scoringTube] < Gdx.graphics.getWidth() / 2) {
			score++;
			scoringTube = (scoringTube + 1) % numberOfTubes;
		}

		if (hit) {
			birdY = Math.max(birdY, 0);
			gameState = GAME_OVER;
			if (score > bestScore) {
				bestScore = score;
				preferences.putInteger("best", bestScore);
				preferences.flush();
			}
		}
	}

	private void draw() {
		batch.begin();
		batch.draw(background, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

		if (gameState != WAITING) {
			for (int i = 0; i < numberOfTubes; i++) {
				drawTopTube(topTubeRectangles[i]);
				drawBottomTube(bottomTubeRectangles[i]);
			}
		}

		Texture bird = birds[(int) (flapTime / FLAP_SECONDS) % birds.length];
		batch.draw(bird, Gdx.graphics.getWidth() / 2 - bird.getWidth() / 2, birdY);

		if (gameState == GAME_OVER) {
			batch.draw(gameover, Gdx.graphics.getWidth() / 2 - gameover.getWidth() / 2, Gdx.graphics.getHeight() / 2 - gameover.getHeight() / 2);
			bestFont.draw(batch, "Mejor: " + bestScore, 100, 300);
		}

		scoreFont.draw(batch, String.valueOf(score), 100, 200);
		batch.end();
	}

	// La boca del tubo se dibuja con su tamaño y lo que falta hasta el borde se rellena estirando el cuerpo
	private void drawTopTube(Rectangle r) {
		int h = topTube.getHeight();
		batch.draw(topTube, r.x, r.y);
		if (r.height > h) {
			batch.draw(topTube, r.x, r.y + h, r.width, r.height - h, 0, h / 2, topTube.getWidth(), 1, false, false);
		}
	}

	private void drawBottomTube(Rectangle r) {
		int h = bottomTube.getHeight();
		batch.draw(bottomTube, r.x, r.y + r.height - h);
		if (r.height > h) {
			batch.draw(bottomTube, r.x, r.y, r.width, r.height - h, 0, h / 2, bottomTube.getWidth(), 1, false, false);
		}
	}

	@Override
	public void dispose () {
		batch.dispose();
		background.dispose();
		gameover.dispose();
		scoreFont.dispose();
		bestFont.dispose();
		for (Texture bird : birds) {
			bird.dispose();
		}
		topTube.dispose();
		bottomTube.dispose();
	}
}
