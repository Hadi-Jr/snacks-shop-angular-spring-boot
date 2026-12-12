const path = require('node:path');
const fs = require('node:fs');
const {spawnSync} = require('node:child_process');
const frontend = path.join(__dirname, 'src/main/resources/static');

function npm(args) {
  const result = spawnSync(process.execPath, [process.env.npm_execpath, ...args], {cwd: frontend, stdio: 'inherit'});
  if (result.error) throw result.error;
  if (result.status !== 0) process.exit(result.status ?? 1);
}

if (!fs.existsSync(path.join(frontend, 'node_modules/@angular/cli/bin/ng.js'))) npm(['ci']);
npm(['start']);
