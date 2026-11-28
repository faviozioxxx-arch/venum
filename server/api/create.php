<?php
header('Content-Type: application/json; charset=utf-8');
$configPath = dirname(__DIR__) . '/config.php';
if (!is_file($configPath)) { http_response_code(503); echo json_encode(['error'=>'Server not configured']); exit; }
$config = require $configPath;
$token = $_SERVER['HTTP_X_VENOM_ADMIN'] ?? '';
if (!hash_equals($config['admin_token'], $token)) { http_response_code(403); echo json_encode(['error'=>'Forbidden']); exit; }
$body = json_decode(file_get_contents('php://input'), true) ?: [];
$tier = strtoupper((string)($body['tier'] ?? ''));
$days = ['TEST'=>7, 'WEEK'=>7, 'MONTH'=>30, 'LIFETIME'=>null];
if (!array_key_exists($tier, $days)) { http_response_code(400); echo json_encode(['error'=>'Unknown tier']); exit; }
$alphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
$key = 'VENOM-';
for ($i=0; $i<4; $i++) { if ($i) $key .= '-'; for ($j=0; $j<4; $j++) $key .= $alphabet[random_int(0, strlen($alphabet)-1)]; }
$expires = $days[$tier] === null ? null : gmdate('Y-m-d H:i:s', time() + $days[$tier] * 86400);
try {
  $pdo = new PDO('mysql:host='.$config['db_host'].';dbname='.$config['db_name'].';charset=utf8mb4', $config['db_user'], $config['db_pass'], [PDO::ATTR_ERRMODE=>PDO::ERRMODE_EXCEPTION]);
  $stmt = $pdo->prepare('INSERT INTO venom_licenses (key_hash, tier, created_at, expires_at) VALUES (?, ?, UTC_TIMESTAMP(), ?)');
  $stmt->execute([hash('sha256', $key), $tier, $expires]);
  echo json_encode(['key'=>$key, 'tier'=>$tier, 'expires_at'=>$expires ?? 'Never']);
} catch (Throwable $e) { http_response_code(500); echo json_encode(['error'=>'Could not create key']); }
