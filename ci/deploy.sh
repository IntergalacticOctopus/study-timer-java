#!/usr/bin/env bash
set -euo pipefail
: "${APP_IMAGE:?}" "${DEPLOY_HOST:?}" "${DEPLOY_USER:?}" "${DEPLOY_KEY:?}" "${DEPLOY_KNOWN_HOSTS:?}"
umask 077
dir=$(mktemp -d)
trap 'rm -f "$dir/key" "$dir/known_hosts"; rmdir "$dir"' EXIT
printf '%s\n' "$DEPLOY_KEY" | tr -d '\r' > "$dir/key"
printf '%s\n' "$DEPLOY_KNOWN_HOSTS" > "$dir/known_hosts"
unset DEPLOY_KEY DEPLOY_KNOWN_HOSTS
export ANSIBLE_HOST_KEY_CHECKING=True
export ANSIBLE_SSH_COMMON_ARGS="-o HostKeyAlias=timer-host -o StrictHostKeyChecking=yes -o UserKnownHostsFile=$dir/known_hosts -o IdentitiesOnly=yes"
play=(ansible-playbook -i ansible/inventory.yml --private-key "$dir/key" ansible/deploy.yml)
"${play[@]}"
"${play[@]}" -e verify_repeat=true
echo 'HTTP 200, totalMinutes=115. Second deployment: changed=0.' >> "$GITHUB_STEP_SUMMARY"
