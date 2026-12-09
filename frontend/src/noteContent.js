const prefix = "NOTE-RICH/1\n";
const tags = new Set(
  "P DIV BR B STRONG I EM U S STRIKE SUB SUP H2 H3 BLOCKQUOTE UL OL LI FONT SPAN".split(
    " ",
  ),
);
const blocks = new Set("P DIV H2 H3 BLOCKQUOTE UL OL LI".split(" "));

// Rebuild only the elements and formatting this editor supports.
function copyChildren(source, target) {
  for (const child of source.childNodes) {
    if (child.nodeType === Node.TEXT_NODE) {
      target.append(child.textContent);
      continue;
    }
    if (child.nodeType !== Node.ELEMENT_NODE) continue;
    if (!tags.has(child.tagName)) {
      copyChildren(child, target);
      continue;
    }
    const copy = document.createElement(child.tagName.toLowerCase());
    const align = child.style.textAlign || child.getAttribute("align");
    if (["left", "center", "right", "justify"].includes(align))
      copy.style.textAlign = align;
    const style = child.style;
    if (["bold", "normal", "700"].includes(style.fontWeight))
      copy.style.fontWeight = style.fontWeight;
    if (["italic", "normal"].includes(style.fontStyle))
      copy.style.fontStyle = style.fontStyle;
    if (
      ["underline", "line-through", "none"].includes(style.textDecorationLine)
    ) {
      copy.style.textDecorationLine = style.textDecorationLine;
    }
    if (["Arial", "Georgia", "monospace"].includes(style.fontFamily))
      copy.style.fontFamily = style.fontFamily;
    if (
      ["small", "medium", "large", "x-large", "xx-large"].includes(
        style.fontSize,
      )
    )
      copy.style.fontSize = style.fontSize;
    if (child.tagName === "FONT") {
      const face = child.getAttribute("face");
      const size = child.getAttribute("size");
      if (["Arial", "Georgia", "monospace"].includes(face))
        copy.setAttribute("face", face);
      if (/^[1-7]$/.test(size)) copy.setAttribute("size", size);
    }
    copyChildren(child, copy);
    target.append(copy);
  }
}

function richDocument(value) {
  if (!value.startsWith(prefix)) return null;
  try {
    const html = JSON.parse(value.slice(prefix.length));
    if (typeof html !== "string") return null;
    const inert = document.createElement("template");
    inert.innerHTML = html;
    const doc = document.createElement("div");
    copyChildren(inert.content, doc);
    return doc;
  } catch {
    return null;
  }
}

export function loadContent(editor, value) {
  const doc = richDocument(value);
  if (doc) editor.replaceChildren(...doc.childNodes);
  else editor.innerText = value;
}

function readText(parent) {
  let text = "";
  for (const child of parent.childNodes) {
    if (child.nodeType === Node.TEXT_NODE) text += child.textContent;
    else if (child.nodeName === "BR") text += "\n";
    else {
      if (blocks.has(child.nodeName) && text && !text.endsWith("\n"))
        text += "\n";
      text += readText(child);
      if (blocks.has(child.nodeName) && !text.endsWith("\n")) text += "\n";
    }
  }
  return text;
}

export function noteText(value) {
  const doc = richDocument(value);
  return doc ? readText(doc).trimEnd() : value;
}

export function saveContent(editor) {
  const clean = document.createElement("div");
  copyChildren(editor, clean);
  const text = readText(clean);
  if (!text.trim()) return "";
  if (!clean.children.length && !text.startsWith(prefix)) return text;
  return prefix + JSON.stringify(clean.innerHTML);
}
