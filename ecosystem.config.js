module.exports = {
  apps: [{
    name: 'steve',
    script: '/usr/bin/java',
    args: '-jar /opt/steve/target/steve.jar --spring.profiles.active=prod',
    cwd: '/opt/steve',
    instances: 1,
    autorestart: true,
    watch: false,
    max_memory_restart: '1G',
    env: {
      NODE_ENV: 'production',
      JAVA_HOME: '/usr/lib/jvm/java-21-openjdk-amd64'
    },
    error_file: '/opt/steve/logs/pm2-error.log',
    out_file: '/opt/steve/logs/pm2-out.log',
    log_date_format: 'YYYY-MM-DD HH:mm:ss Z',
    merge_logs: true
  }]
};
