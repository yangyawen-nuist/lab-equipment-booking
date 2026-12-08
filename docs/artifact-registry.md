# Publishing a container image

Build the image with a version tag. Replace `<registry>` and `<namespace>` with your registry host and namespace before running the commands.

```bash
docker build -t lab-equipment-booking:1.0.0 .
docker tag lab-equipment-booking:1.0.0 <registry>/<namespace>/lab-equipment-booking:1.0.0
docker login <registry>
docker push <registry>/<namespace>/lab-equipment-booking:1.0.0
docker pull <registry>/<namespace>/lab-equipment-booking:1.0.0
```

Store registry credentials in repository secrets for CI. Pin the image by digest when a deployment must use the exact same image.
