# 画像仕分けWebアプリ

画像を、ブラウザ上で効率的に仕分け・管理・選別するためのWebアプリケーションです。

## 機能

- **プロジェクト管理** — ZIPをアップロードして画像セットをプロジェクト単位で管理
- **画像仕分け** — スター評価・投稿済みフラグ・タグ付けで画像を整理
- **フィルタリング・ソート** — 評価・投稿状態・タグで絞り込み、評価順で並び替え
- **列数切り替え** — 1 / 2 / 4 / 6列でグリッド表示を調整
- **画像モーダル** — クリックで拡大表示、キーボード（←→）で前後移動
- **ダウンロード** — 選択した画像をZIPで一括ダウンロード（ファイル名・形式・JPG品質を設定可能）
- **ユーザー管理** — マルチユーザー対応、管理者によるロール・有効化の制御

## 技術スタック

| カテゴリ | 技術 |
|---|---|
| 言語 | Java 21 |
| フレームワーク | Spring Boot 3.5.13 |
| 認証 | Spring Security |
| DB アクセス | Spring Data JPA / Hibernate |
| テンプレート | Thymeleaf |
| フロントエンド | Alpine.js 3.14.1 / TailwindCSS |
| 画像処理 | Thumbnailator 0.4.20 |
| DB | MySQL 8.0（Docker） |
| GUI Tool | phpMyAdmin（Docker） |

## 起動手順

### 1. 前提条件

- Java 21
- Docker / Docker Compose

### 2. DBを起動する

```bash
docker compose up -d
```

| サービス | URL |
|---|---|
| MySQL | localhost:3306 |
| phpMyAdmin | http://localhost:8888 |

### 3. アプリを起動する

```bash
./mvnw spring-boot:run
```

ブラウザで http://localhost:8080 にアクセスしてください。

初回アクセス時にアカウント登録画面からユーザーを作成できます。

### 4. DBをリセットしたいとき

```bash
docker compose down -v && docker compose up -d
```

## ディレクトリ構成

```
filemng/
├── src/
│   └── main/
│       ├── java/com/yourname/filemng/
│       │   ├── config/       # Security・MVC設定
│       │   ├── controller/   # リクエスト処理
│       │   ├── entity/       # DBエンティティ
│       │   ├── form/         # フォームオブジェクト
│       │   ├── repository/   # DBアクセス
│       │   └── service/      # ビジネスロジック
│       └── resources/
│           ├── templates/    # Thymeleafテンプレート
│           └── application.yaml
├── uploads/                  # アップロードファイル保存先（gitignore）
│   └── projects/{id}/
│       ├── thumbnail.jpg
│       ├── original.zip
│       └── images/
├── docker-compose.yml
└── pom.xml
```

## 設定

`src/main/resources/application.yaml` の主な設定項目：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/filemng
    username: appuser
    password: password

app:
  upload-dir: ./uploads   # 画像の保存先ディレクトリ
```

## 注意事項

- `uploads/` ディレクトリはgitignore対象です。バックアップは別途行ってください（ローカルで実行するときのみ）。
- ZIPに含まれるドット始まりのファイル（`.xxx.png` など）はアップロード時に除外されます。
- 対応画像形式：PNG / JPG / JPEG / WEBP
- 画面デザインは最低限となっています。
