# deploy.ps1 - 将风险控制系统部署到 k3s（PowerShell，不用 git bash）
# 前置（仅首次）：
#   bash cicd/scripts/win11-docker-registry-trust.sh   # Docker VM 信任私有 CA
#   docker login registry.galaxy.local:30500           # 凭据见 master /root/registry-credentials.txt
# 用法：powershell -ExecutionPolicy Bypass -File k8s/deploy.ps1
param(
  [string]$Registry     = 'registry.galaxy.local:30500',
  [string]$ImageNs      = 'riskcontrol',
  [string]$AppName      = 'riskcontrol-app',
  [string]$Ns           = 'riskcontrol',
  [string]$MysqlRootPwd = 'ChangeMe_2026!',
  [string]$Master       = 'k3s-master',
  [string]$NodePortIP   = '192.168.31.77',
  [int]   $NodePort      = 30097
)
$ErrorActionPreference = 'Stop'
$RepoDir = (Split-Path -Parent $MyInvocation.MyCommand.Definition) | Split-Path -Parent
$Tag  = (git -C $RepoDir rev-parse --short HEAD).Trim()
$Image = $Registry + '/' + $ImageNs + '/' + $AppName + ':git-' + $Tag
$jar   = Join-Path $RepoDir 'application/target/riskcontrol-application.jar'
$Curl  = 'C:\ProgramData\chocolatey\bin\curl.exe'

Write-Host ('== 0) repo ' + $RepoDir + ' @ ' + $Tag + ' ==')

Write-Host '== 1) build jar =='
Push-Location $RepoDir
try { mvn -q -pl application -am clean package -DskipTests } finally { Pop-Location }
if (-not (Test-Path $jar)) { throw ('jar missing: ' + $jar) }

Write-Host ('== 2) build & push image ' + $Image + ' ==')
docker build -t $Image -f (Join-Path $RepoDir 'k8s/Dockerfile') $RepoDir
docker push $Image

Write-Host '== 3) apply to k3s =='
$kg = Join-Path $RepoDir 'k8s'
scp -o BatchMode=yes -r $kg ($Master + ':/tmp/rc-k8s')
$remote = 'set -e' +
  '; k3s kubectl apply -f /tmp/rc-k8s/namespace.yaml' +
  '; k3s kubectl get secret galaxy-registry -n middleware -o yaml | sed ' + "''" + 's/namespace: middleware/namespace: ' + $Ns + '/' + "''" + ' | k3s kubectl apply -f -' +
  '; k3s kubectl -n ' + $Ns + ' create secret generic riskcontrol-db --from-literal=mysql-password=' + $MysqlRootPwd + ' --dry-run=client -o yaml | k3s kubectl apply -f -' +
  '; k3s kubectl -n ' + $Ns + ' apply -f /tmp/rc-k8s/deployment.yaml -f /tmp/rc-k8s/service.yaml' +
  '; k3s kubectl -n ' + $Ns + ' rollout status deployment/' + $Ns + ' --timeout=180s'
ssh -o BatchMode=yes $Master $remote

Write-Host '== 4) smoke (NodePort) =='
$Base = 'http://' + $NodePortIP + ':' + $NodePort + '/riskcontrol'
$BlackJson = '@' + (Join-Path $RepoDir 'curl-list-black.json')
& $Curl -sS --max-time 15 ($Base + '/api/v1/health')
& $Curl -sS --max-time 15 -X POST ($Base + '/api/v1/decisions/evaluate') -H 'Content-Type: application/json' -H 'X-Request-Id: CURL-LIST-BLACK-001' --data-binary $BlackJson

Write-Host ('DEPLOY_OK image=' + $Image + ' ns=' + $Ns + ' nodeport=' + $NodePort)
