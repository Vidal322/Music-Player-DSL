// scripts/run-mydsl.ts
import { readFileSync } from "fs";
import { NodeFileSystem } from "langium/node";
import { createExternalDslServices } from "./external-dsl-module.js";
//import { AstNode, AstUtils } from "langium";
import { isSequence, Sequence } from "./generated/ast.js";
import { URI } from "vscode-uri";

import path from "path";

import { fileURLToPath } from "url";
//import { writeFileSync } from "fs";
import fs from "fs";

import java from "java";

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

// 1. Bootstrap Langium services (parser, validator, workspace, etc.)
const services = createExternalDslServices(NodeFileSystem).ExternalDsl;

// 2. Read source file
const filePath = process.argv[2];
if (!filePath) {
  console.error("Usage: node run-mydsl.js <file.mydsl>");
  process.exit(1);
}
const source = readFileSync(filePath, "utf-8");

// 3. Create a document in the Langium workspace
const documents = services.shared.workspace.LangiumDocuments;
const document = documents.createDocument(URI.file(filePath), source);

// 4. Build the document (runs parser + validation)~
// The 'await' is important, otherwise several services, such as diagnostics and linking, might not have been performed
await services.shared.workspace.DocumentBuilder.build([document], {
  validation: true,
});

// Report diagnostics if any
/*
if (document.diagnostics === undefined) {
  console.error('Could not open document: ' + filePath);
  process.exit(1);
}
*/

if (document.diagnostics !== undefined && document.diagnostics.length > 0) {
  console.error("Errors:", document.diagnostics);
  process.exit(1);
}

// 5. Access the AST root
const root = document.parseResult.value as any;

if(isSequence(root)) {
  root.Tracks[0].
}

// 6. Configure the java environment

const jarFolderPath = path.join(
  __dirname,
  "../../../",
  "java_binaries/lib",
  ""
);

// Load each JAR file
const files = fs.readdirSync(jarFolderPath, { recursive: true });

for (const file of files) {
  if (typeof file === "string") {
    if (file.endsWith(".jar")) {
      java.classpath.push(path.join(jarFolderPath, file));
    }
  }
}

// Create example file
//const examplePath = "output_2.txt";
//writeFileSync(examplePath, "Running path 2, calling Java directly", "utf-8");

// 7. Call the Java classes

// Import your Java class
const Launcher = java.import("pt.up.fe.els2025.Launcher");

// Call a static method (sync)
Launcher.execute("main");
