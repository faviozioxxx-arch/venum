<?php
header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');
$configPath = dirname(__DIR__) . '/config.php';
if (!is_file($configPath)) { http_response_code(503); echo json_encode(['valid'=>false,'message'=>'License server is not configured']); exit; }
$config = require $configPath;
try {
  $pdo = new PDO('mysql:host='.$config['db_host'].';dbname='.$config['db_name'].';charset=utf8mb4', $config['db_user'], $config['db_pass'], [PDO::ATTR_ERRMODE=>PDO::ERRMODE_EXCEPTION]);
  $body = json_decode(file_get_contents('php://input'), true, 512, JSON_THROW_ON_ERROR);
  $key = strtoupper(trim((string)($body['key'] ?? '')));
  if ($key === '' || strlen($key) > 96) { http_response_code(400); echo json_encode(['valid'=>false,'message'=>'Enter a valid key']); exit; }
  $stmt = $pdo->prepare('SELECT tier, expires_at, revoked FROM venom_licenses WHERE key_hash = ? LIMIT 1');
  $stmt->execute([hash('sha256', $key)]);
  $row = $stmt->fetch(PDO::FETCH_ASSOC);
  if (!$row || (int)$row['revoked'] === 1) { http_response_code(403); echo json_encode(['valid'=>false,'message'=>'Key is invalid or revoked']); exit; }
  if ($row['expires_at'] !== null && strtotime($row['expires_at'].' UTC') <= time()) { http_response_code(403); echo json_encode(['valid'=>false,'message'=>'Key expired']); exit; }
  echo json_encode(['valid'=>true,'message'=>'License active: '.$row['tier'],'expires_at'=>$row['expires_at'] ?? 'Never']);
} catch (Throwable $e) { http_response_code(500); echo json_encode(['valid'=>false,'message'=>'License service error']); }
