module.exports = {
  apps: [{
    name: 'steve',
    script: '/usr/bin/java',
    // JVM heap limit keeps process under PM2 max_memory_restart to avoid restart loops
    args: '-Xms256m -Xmx768m -XX:+UseG1GC -jar /opt/steve/target/steve.jar --spring.profiles.active=prod',
    cwd: '/opt/steve',
    instances: 1,
    autorestart: true,
    watch: false,
    max_memory_restart: '1G',
    exp_backoff_restart_delay: 2000,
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
